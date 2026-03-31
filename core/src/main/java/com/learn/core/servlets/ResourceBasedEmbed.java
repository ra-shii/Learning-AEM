package com.learn.core.servlets;

import com.learn.core.services.ClientlibService;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.SlingHttpServletResponse;
import org.apache.sling.api.resource.*;
import org.apache.sling.api.servlets.HttpConstants;
import org.apache.sling.api.servlets.SlingSafeMethodsServlet;
import org.apache.sling.servlets.annotations.SlingServletResourceTypes;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

import javax.servlet.Servlet;
import java.io.IOException;
import java.security.MessageDigest;

@Component(service = Servlet.class)
@SlingServletResourceTypes(
        resourceTypes = "learn/components/newComponent",
        selectors = "pageSpecific",
        extensions = {"css", "js"},
        methods = HttpConstants.METHOD_GET
)
public class ResourceBasedEmbed extends SlingSafeMethodsServlet {

    @Reference
    private ClientlibService clientlibService;

    @Override
    protected void doGet(SlingHttpServletRequest request,
                         SlingHttpServletResponse response) throws IOException {

        String[] selectors = request.getRequestPathInfo().getSelectors();
        String extension = request.getRequestPathInfo().getExtension();

        if (selectors.length < 1 || selectors.length > 2) {
            response.sendError(400, "Invalid selector usage");
            return;
        }

        Resource resource = request.getResource();
        Resource content = "jcr:content".equals(resource.getName())
                ? resource
                : resource.getChild("jcr:content");

        if (content == null) {
            response.sendError(404, "No jcr:content found");
            return;
        }

        ValueMap props = content.getValueMap();
        String[] categories = props.get("clientlibs", String[].class);

        if (categories == null || categories.length == 0) {
            response.sendError(404, "No clientlibs found");
            return;
        }

        byte[] result;
        if ("css".equalsIgnoreCase(extension)) {
            response.setContentType("text/css");
            result = clientlibService.getCss(request, categories);
        } else {
            response.setContentType("application/javascript");
            result = clientlibService.getJs(request, categories);
        }

        if (result == null || result.length == 0) {
            response.sendError(500, "Empty clientlib bundle");
            return;
        }

        String hash = generateHash(result);

        if (selectors.length == 1) {
            String redirectUrl = resource.getPath()
                    + ".pageSpecific." + hash + "." + extension;

            response.sendRedirect(redirectUrl);
            return;
        }

        String incomingHash = selectors[1];

        if (!hash.equals(incomingHash)) {
            String correctUrl = resource.getPath()
                    + ".pageSpecific." + hash + "." + extension;

            response.sendRedirect(correctUrl);
            return;
        }

        response.setHeader("Cache-Control", "max-age=31536000, public");
        response.getOutputStream().write(result);
    }

    private String generateHash(byte[] content) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] digest = md.digest(content);

            StringBuilder sb = new StringBuilder();
            for (byte b : digest) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception e) {
            return "default";
        }
    }
}