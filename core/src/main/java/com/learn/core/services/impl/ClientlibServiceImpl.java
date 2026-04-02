package com.learn.core.services.impl;

import com.adobe.granite.ui.clientlibs.HtmlLibraryManager;
import com.learn.core.services.ClientlibService;
import org.apache.sling.api.SlingHttpServletRequest;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

import java.io.*;
import java.net.URL;
import java.util.*;
import java.util.regex.*;

@Component(service = ClientlibService.class)
public class ClientlibServiceImpl implements ClientlibService {
    @Reference
    private HtmlLibraryManager htmlLibraryManager;
    @Override
    public byte[] getCss(SlingHttpServletRequest request, String[] categories) {
        return generateBundle(request, categories, "css");
    }
    @Override
    public byte[] getJs(SlingHttpServletRequest request, String[] categories) {
        return generateBundle(request, categories, "js");
    }
    private byte[] generateBundle(SlingHttpServletRequest request, String[] categories, String type) {
        try {
            StringWriter tempWriter = new StringWriter();
            if ("css".equalsIgnoreCase(type)) {
                htmlLibraryManager.writeCssInclude(request, tempWriter, categories);
            } else {
                htmlLibraryManager.writeJsInclude(request, tempWriter, categories);
            }

            String includesHtml = tempWriter.toString();
            List<String> urls = extractUrls(includesHtml);
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            for (String url : urls) {
                try (InputStream is = fetchClientlibStream(request, url)) {
                    if (is != null) {
                        outputStream.write(is.readAllBytes());
                        outputStream.write("\n\n".getBytes());
                    }
                } catch (Exception ignored) {}
            }
            return outputStream.toByteArray();
        } catch (Exception e) {
            return new byte[0];
        }
    }
    private List<String> extractUrls(String html) {
        List<String> urls = new ArrayList<>();
        Pattern pattern = Pattern.compile("(href|src)=\"([^\"]+)\"");
        Matcher matcher = pattern.matcher(html);
        while (matcher.find()) {
            urls.add(matcher.group(2));
        }
        return urls;
    }
    private InputStream fetchClientlibStream(SlingHttpServletRequest request, String url) {
        try {
            if (url.startsWith("/")) {
                URL fullUrl = new URL(
                        request.getScheme(),
                        request.getServerName(),
                        request.getServerPort(),
                        url
                );
                return fullUrl.openStream();
            }
        } catch (Exception ignored) {}
        return null;
    }
}