package com.beanshellxmllinter.extract;

import org.xml.sax.EntityResolver;
import org.xml.sax.InputSource;

import java.io.StringReader;

/**
 * SailPoint IIQ Rule XML declares a DOCTYPE referencing "sailpoint.dtd", which is
 * neither present locally nor resolvable over the network. Without this resolver
 * (belt-and-suspenders alongside the parser feature flags), a JAXP implementation
 * that doesn't fully honor those flags could attempt to fetch it and hang/fail in CI.
 */
public final class SafeEntityResolver implements EntityResolver {

    @Override
    public InputSource resolveEntity(String publicId, String systemId) {
        return new InputSource(new StringReader(""));
    }
}
