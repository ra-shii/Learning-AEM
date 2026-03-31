package com.learn.core.models;

import com.learn.core.services.ClientlibService;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.models.annotations.*;
import org.apache.sling.models.annotations.injectorspecific.*;

import java.security.MessageDigest;
import java.util.*;

@Model(adaptables = SlingHttpServletRequest.class)
public class CLHashModel {

    @OSGiService
    private ClientlibService clientlibService;

    @Self
    private SlingHttpServletRequest request;

    public String getCssHash() {

        if (clientlibService == null) {
            return "noservice";
        }

        String[] categories = getCategories();

        if (categories.length == 0) {
            return "noclientlibs";
        }

        byte[] content = clientlibService.getCss(request, categories);

        return generateHash(content, categories);
    }

    private String[] getCategories() {

        Resource resource = request.getResource();

        Resource jcrContent = "jcr:content".equals(resource.getName())
                ? resource
                : resource.getChild("jcr:content");

        if (jcrContent != null) {
            return jcrContent.getValueMap().get("clientlibs", new String[0]);
        }

        return new String[0];
    }

    private String generateHash(byte[] content, String[] categories) {

        try {
            MessageDigest md = MessageDigest.getInstance("MD5");

            // ✅ stable ordering
            List<String> list = Arrays.asList(categories);
            Collections.sort(list);

            for (String cat : list) {
                md.update(cat.getBytes());
            }

            md.update(content);

            byte[] digest = md.digest();

            return toHex(digest);

        } catch (Exception e) {
            e.printStackTrace();
            return "default";
        }
    }

    private String toHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }
}