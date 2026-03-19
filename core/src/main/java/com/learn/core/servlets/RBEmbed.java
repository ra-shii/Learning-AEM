package com.learn.core.servlets;

import com.learn.core.services.ClientlibService;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.SlingHttpServletResponse;
import org.apache.sling.api.SlingServletException;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.api.resource.ValueMap;
import org.apache.sling.api.servlets.HttpConstants;
import org.apache.sling.api.servlets.SlingAllMethodsServlet;
import org.apache.sling.api.servlets.SlingSafeMethodsServlet;
import org.apache.sling.servlets.annotations.SlingServletResourceTypes;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

import javax.servlet.Servlet;
import java.io.IOException;

@Component(service= Servlet.class)
@SlingServletResourceTypes(resourceTypes = "learn/components/newComponent",
selectors = "pageSpeacific1",
extensions = {"css","js"},
methods= HttpConstants.METHOD_GET)

public class RBEmbed extends SlingSafeMethodsServlet
{
    @Reference
   private ClientlibService cls ;

    @Override
    protected void doGet (SlingHttpServletRequest request , SlingHttpServletResponse response) throws SlingServletException , IOException
    {

        Resource resource = request.getResource();
        Resource content ;
        if("jcr:content".equalsIgnoreCase(resource.getName()))
        {
            content = resource ;
        }
        else
        {
            content = resource.getChild("jcr:content");
        }
        if(content==null)
        {
            response.getWriter().write("jcr:content not found here");
            return ;
        }
        ValueMap properties = content.getValueMap();
        String[] categories = properties.get("clientlibs",String[].class);
        if(categories == null || categories.length==0)
        {
            response.getWriter().write("Categories are empty");
            return ;
        }
        String ext = request.getRequestPathInfo().getExtension();
        byte[] result ;
        if(ext.equalsIgnoreCase("css"))
        { response.setContentType("text/css");
            result = cls.getCss(request,categories);
        }
        else
        {
            response.setContentType("application/javascript");
            result = cls.getJs(request,categories);
        }
        response.getOutputStream().write(result);
    }


}
