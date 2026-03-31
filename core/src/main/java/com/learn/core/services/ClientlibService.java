package com.learn.core.services;

import org.apache.sling.api.SlingHttpServletRequest;

public interface ClientlibService
{
    byte[] getCss(SlingHttpServletRequest request, String[] categories);
    byte[] getJs(SlingHttpServletRequest request, String[] categories);
}
