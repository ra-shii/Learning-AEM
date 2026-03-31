//package com.learn.core.services.impl;
//
//import com.adobe.granite.ui.clientlibs.HtmlLibraryManager;
//import com.learn.core.services.ClientlibService;
//import org.apache.sling.api.SlingHttpServletRequest;
//import org.apache.sling.api.resource.*;
//import org.osgi.service.component.annotations.*;
//
//import java.io.*;
//import java.net.URL;
//import java.nio.charset.StandardCharsets;
//import java.util.*;
//import java.util.regex.*;
//
//@Component(service = ClientlibService.class)
//public class ClientlibVar implements ClientlibService {
//
//    @Reference
//    private HtmlLibraryManager htmlLibraryManager;
//
//    @Override
//    public byte[] getCss(SlingHttpServletRequest request, String[] categories) {
//        return generateBundle(request, categories, "css");
//    }
//
//    @Override
//    public byte[] getJs(SlingHttpServletRequest request, String[] categories) {
//        return generateBundle(request, categories, "js");
//    }
//
//    private byte[] generateBundle(SlingHttpServletRequest request, String[] categories, String type) {
//
//        try {
//            StringWriter writer = new StringWriter();
//
//            if ("css".equalsIgnoreCase(type)) {
//                htmlLibraryManager.writeCssInclude(request, writer, categories);
//            } else {
//                htmlLibraryManager.writeJsInclude(request, writer, categories);
//            }
//
//            String html = writer.toString();
//
//            List<String> urls = extractUrls(html);
//
//            // ✅ IMPORTANT: stable order
//            Collections.sort(urls);
//
//            ByteArrayOutputStream output = new ByteArrayOutputStream();
//
//            for (String url : urls) {
//
//                try (InputStream is = fetchStream(request, url)) {
//
//                    if (is != null) {
//                        copyStream(is, output);
//                        output.write("\n".getBytes(StandardCharsets.UTF_8));
//                    } else {
//                        System.out.println("NULL stream for: " + url);
//                    }
//
//                } catch (Exception e) {
//                    e.printStackTrace();
//                }
//            }
//
//            return output.toByteArray();
//
//        } catch (Exception e) {
//            e.printStackTrace();
//            return new byte[0];
//        }
//    }
//
//    private List<String> extractUrls(String html) {
//
//        List<String> urls = new ArrayList<>();
//
//        Pattern pattern = Pattern.compile("(href|src)=\"([^\"]+)\"");
//        Matcher matcher = pattern.matcher(html);
//
//        while (matcher.find()) {
//            urls.add(matcher.group(2));
//        }
//
//        return urls;
//    }
//
//    private InputStream fetchStream(SlingHttpServletRequest request, String url) {
//
//        try {
//            if (url.startsWith("/")) {
//                URL fullUrl = new URL(
//                        request.getScheme(),
//                        request.getServerName(),
//                        request.getServerPort(),
//                        url
//                );
//                return fullUrl.openStream(); // ⚠️ still using HTTP (ok for now)
//            }
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//
//        return null;
//    }
//    private void copyStream(InputStream is, OutputStream os) throws IOException
//    {byte[] buffer = new byte[8192];
//        int len;
//        while ((len = is.read(buffer)) != -1) {
//            os.write(buffer, 0, len);
//        }
//    }
//}