package com.learn.core.servlets;

import com.adobe.granite.ui.clientlibs.HtmlLibraryManager;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.SlingHttpServletResponse;
import org.apache.sling.api.servlets.SlingSafeMethodsServlet;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

import javax.servlet.Servlet;
import java.io.*;
import java.net.URL;
import java.util.*;
import java.util.regex.*;

@Component(
        service = Servlet.class,
        property = {
                "sling.servlet.paths=/bin/runtime-bundle",
                "sling.servlet.methods=GET"
        }
)
public class RuntimeBundleServlet extends SlingSafeMethodsServlet {
    @Reference
    private HtmlLibraryManager htmlLibraryManager;
    @Override
    protected void doGet(SlingHttpServletRequest request,SlingHttpServletResponse response) throws IOException
    {   String libsParam = request.getParameter("libs");
        String type = request.getParameter("type");
        if (libsParam == null || libsParam.isEmpty()) {
            response.getWriter().write("Missing libs param");
            return;
        }

        String[] categories = libsParam.split(",");gi
        StringWriter tempWriter = new StringWriter();

        if ("css".equalsIgnoreCase(type)) {
            htmlLibraryManager.writeCssInclude(request, tempWriter, categories);
            response.setContentType("text/css");
        } else {
            htmlLibraryManager.writeJsInclude(request, tempWriter, categories);
            response.setContentType("application/javascript");
        }
        String includesHtml = tempWriter.toString();
        // Step 2: Extract URLs from <link> / <script>
        List<String> urls = extractUrls(includesHtml);
        //  Merge content
        OutputStream out = response.getOutputStream();

        for (String url : urls) {
            try {
                InputStream is = fetchClientlibStream(request, url);
                if (is != null) {
                    out.write(is.readAllBytes());
                    out.write("\n\n".getBytes());
                    is.close();
                }
            } catch (Exception e) {
            }
        }

        out.flush();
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
                URL fullUrl = new URL(request.getScheme(), request.getServerName(),
                        request.getServerPort(), url);
                return fullUrl.openStream();
            }
        } catch (Exception ignored) {}
        return null;
    }
}