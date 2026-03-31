package com.learn.core.models;

import com.learn.core.services.ClientlibService;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.models.annotations.Model;
import org.apache.sling.models.annotations.injectorspecific.OSGiService;
import org.apache.sling.models.annotations.injectorspecific.Self;

import java.security.MessageDigest;
@Model(adaptables = SlingHttpServletRequest.class)
public class ClientlibHashModel {
    @OSGiService
    private ClientlibService clientlibService;

    @Self
    private SlingHttpServletRequest request;

    public String getCssHash() {
        String[] categories = getCategories();
        if (categories.length == 0) return "noclientlibs";
        return hash(clientlibService.getCss(request, categories), categories);
    }

    private String[] getCategories() {
        Resource resource = request.getResource();
        Resource jcrContent = "jcr:content".equals(resource.getName()) ? resource : resource.getChild("jcr:content");
        return jcrContent != null
                ? jcrContent.getValueMap().get("customCLCategory", new String[0])
                : new String[0];
    }
    private String hash(byte[] content, String[] categories) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            md.update(String.join(",", categories).getBytes());
            md.update(content);
            return toHex(md.digest());
        } catch (Exception e) {
            return "default";
        }
    }

    private String toHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) sb.append(String.format("%02x", b));
        return sb.toString();
    }
}