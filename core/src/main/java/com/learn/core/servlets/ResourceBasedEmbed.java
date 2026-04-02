package com.learn.core.servlets;

import com.learn.core.services.ClientlibService;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.SlingHttpServletResponse;
import org.apache.sling.api.resource.*;
import org.apache.sling.api.servlets.*;
import org.apache.sling.servlets.annotations.SlingServletResourceTypes;
import org.osgi.service.component.annotations.*;

import javax.servlet.Servlet;
import java.io.IOException;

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

        Resource resource = request.getResource();
        ResourceResolver resolver = request.getResourceResolver();
        Resource content = "jcr:content".equals(resource.getName())
                ? resource
                : resource.getChild("jcr:content");

        if (content == null) {
            response.sendError(404, "No jcr:content");
            return;
        }

        String[] categories = content.getValueMap()
                .get("clientlibs", String[].class);

        if (categories == null || categories.length == 0) {
            response.sendError(404, "No categories found");
            return;
        }

        String ext = request.getRequestPathInfo().getExtension();

     byte[] result;
        if ("css".equalsIgnoreCase(ext)) {
            response.setContentType("text/css");
            result = clientlibService.getCss(request, categories);
            response.getOutputStream().write(clientlibService.getCss(request, categories));
        } else {
            response.setContentType("application/javascript");
            result = clientlibService.getJs(request , categories);
        }

        response.setCharacterEncoding("UTF-8");
        response.getOutputStream().write(result);
    }
}