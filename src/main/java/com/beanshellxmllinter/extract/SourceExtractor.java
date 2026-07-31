package com.beanshellxmllinter.extract;

import org.xml.sax.Attributes;
import org.xml.sax.InputSource;
import org.xml.sax.Locator;
import org.xml.sax.SAXException;
import org.xml.sax.SAXParseException;
import org.xml.sax.XMLReader;
import org.xml.sax.helpers.DefaultHandler;

import javax.xml.parsers.ParserConfigurationException;
import javax.xml.parsers.SAXParser;
import javax.xml.parsers.SAXParserFactory;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Extracts embedded BeanShell {@code <Source>} blocks from a SailPoint IIQ XML file.
 *
 * Reacts to any {@code <Source>} element anywhere in the document (Rules, Workflow
 * steps, Forms, TaskDefinitions all commonly embed BeanShell this way in real IIQ
 * usage) rather than assuming the root element is {@code <Rule>}.
 *
 * Uses SAX with a {@link Locator} rather than DOM: the locator gives line numbers
 * for free, and SAX's characters() callback delivers both CDATA and entity-escaped
 * text through the same decoded path, so both styles seen in real IIQ exports are
 * handled uniformly with no special-casing.
 *
 * IIQ Rule objects carry a {@code language} attribute (e.g. {@code language="beanshell"},
 * {@code language="powershell"}) on the root element that selects which script engine
 * actually runs the {@code <Source>} content - BeanShell is only the default when the
 * attribute is absent. Only the root element's language matters here: Workflow/Form/
 * TaskDefinition exports that also embed {@code <Source>} don't support alternate
 * languages, and always run as BeanShell regardless of root element name. Blocks under
 * a non-BeanShell root are skipped entirely so the real BeanShell parser and the
 * BeanShell-specific lint rules don't run against, say, PowerShell source and produce
 * bogus {@code bsh-syntax-error} findings.
 */
public final class SourceExtractor {

    private static final String SOURCE_ELEMENT = "Source";
    private static final String LANGUAGE_ATTRIBUTE = "language";
    private static final String DEFAULT_LANGUAGE = "beanshell";

    /**
     * @param file XML file to parse
     * @return {@link ExtractionResult.Blocks} on well-formed XML (possibly with zero blocks,
     *         e.g. a non-BeanShell {@code language}), or {@link ExtractionResult.NotWellFormed}
     *         if the file isn't well-formed XML at all. Never throws for a bad input file - parse
     *         failures are reported through the result, not an exception.
     */
    public ExtractionResult extract(Path file) {
        try (InputStream in = java.nio.file.Files.newInputStream(file)) {
            SAXParserFactory factory = SAXParserFactory.newInstance();
            factory.setValidating(false);
            factory.setNamespaceAware(false);
            // The DOCTYPE in SailPoint exports references an unresolvable external
            // "sailpoint.dtd". This is the feature that actually stops the parser
            // from attempting to fetch it (setValidating(false) alone does not).
            factory.setFeature("http://apache.org/xml/features/nonvalidating/load-external-dtd", false);
            factory.setFeature("http://xml.org/sax/features/external-general-entities", false);
            factory.setFeature("http://xml.org/sax/features/external-parameter-entities", false);

            SAXParser saxParser = factory.newSAXParser();
            XMLReader reader = saxParser.getXMLReader();
            reader.setEntityResolver(new SafeEntityResolver());

            Handler handler = new Handler(file.toString());
            reader.setContentHandler(handler);
            reader.setErrorHandler(handler);

            InputSource inputSource = new InputSource(in);
            reader.parse(inputSource);

            return new ExtractionResult.Blocks(handler.blocks, handler.warnings);
        } catch (SAXParseException e) {
            return new ExtractionResult.NotWellFormed(e.getMessage(), e.getLineNumber());
        } catch (SAXException | IOException | ParserConfigurationException e) {
            return new ExtractionResult.NotWellFormed(e.getMessage(), -1);
        }
    }

    private static final class Handler extends DefaultHandler {
        private final String filePath;
        private final List<SourceBlock> blocks = new ArrayList<>();
        private final List<String> warnings = new ArrayList<>();

        private Locator locator;
        private StringBuilder currentContent;
        private int currentStartLine = -1;
        // Counts how many nested <Source> start tags we're currently inside.
        // Expected to be 0 or 1 in real IIQ exports; nesting is handled
        // defensively (warned about, inner content dropped) rather than assumed
        // impossible.
        private int openSourceDepth;
        private boolean rootElementSeen;
        private boolean rootIsBeanshell = true;

        Handler(String filePath) {
            this.filePath = filePath;
        }

        @Override
        public void setDocumentLocator(Locator locator) {
            this.locator = locator;
        }

        @Override
        public void startElement(String uri, String localName, String qName, Attributes attributes) {
            if (!rootElementSeen) {
                rootElementSeen = true;
                String language = attributes.getValue(LANGUAGE_ATTRIBUTE);
                rootIsBeanshell = language == null || language.isBlank() || DEFAULT_LANGUAGE.equalsIgnoreCase(language.trim());
            }

            String name = localName == null || localName.isEmpty() ? qName : localName;
            if (SOURCE_ELEMENT.equals(name)) {
                openSourceDepth++;
                if (openSourceDepth == 1) {
                    currentContent = new StringBuilder();
                    currentStartLine = locator != null ? locator.getLineNumber() : -1;
                } else {
                    warnings.add("nested <Source> element at line "
                            + (locator != null ? locator.getLineNumber() : -1) + ", skipping inner block");
                }
            }
        }

        @Override
        public void characters(char[] ch, int start, int length) {
            if (openSourceDepth == 1) {
                currentContent.append(ch, start, length);
            }
        }

        @Override
        public void ignorableWhitespace(char[] ch, int start, int length) {
            characters(ch, start, length);
        }

        @Override
        public void endElement(String uri, String localName, String qName) {
            String name = localName == null || localName.isEmpty() ? qName : localName;
            if (SOURCE_ELEMENT.equals(name)) {
                if (openSourceDepth == 1) {
                    if (rootIsBeanshell) {
                        blocks.add(new SourceBlock(filePath, currentStartLine, currentContent.toString()));
                    }
                    currentContent = null;
                    currentStartLine = -1;
                }
                openSourceDepth = Math.max(0, openSourceDepth - 1);
            }
        }
    }
}
