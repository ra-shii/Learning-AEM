package com.learn.core.servlets;

import java.io.IOException;
import java.io.PrintWriter;
import javax.servlet.Servlet;

import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.SlingHttpServletResponse;
import org.apache.sling.api.servlets.SlingSafeMethodsServlet;
import org.apache.sling.api.resource.ValueMap;
import org.apache.sling.api.resource.Resource;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

import com.adobe.granite.ui.clientlibs.HtmlLibraryManager;

@Component(
        service = Servlet.class,
        property = {
                "sling.servlet.resourceTypes=cq/Page",
                "sling.servlet.extensions=clientlibs.js",
                "sling.servlet.methods=GET"
        }
)
public class EmbedClientLibs extends SlingSafeMethodsServlet {

    @Reference
    private HtmlLibraryManager htmlLibraryManager;

    @Override
    protected void doGet(SlingHttpServletRequest request,
                         SlingHttpServletResponse response)
            throws IOException {
        response.setContentType("application/javascript");
        Resource pageContent = request.getResource().getChild("jcr:content");
        ValueMap vm = pageContent.getValueMap();

        String[] libs = vm.get("clientlibs", String[].class);

        response.setContentType("text/javascript");
        PrintWriter writer = response.getWriter();

        if (libs != null) {
            for (String lib : libs) {
                htmlLibraryManager.writeJsInclude(request, writer, lib);
            }
        }
    }
}