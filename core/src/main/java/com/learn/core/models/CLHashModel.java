package com.learn.core.models;

import com.day.cq.wcm.api.Page;
import com.day.cq.wcm.api.PageManager;
import com.adobe.granite.ui.clientlibs.HtmlLibraryManager;

import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.resource.Resource;

import org.apache.sling.models.annotations.*;
import org.apache.sling.models.annotations.injectorspecific.*;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.annotation.PostConstruct;
import java.io.ByteArrayOutputStream;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Arrays;

@Model(
        adaptables = SlingHttpServletRequest.class,
        defaultInjectionStrategy = DefaultInjectionStrategy.OPTIONAL
)
public class CLHashModel {

    private static final Logger log = LoggerFactory.getLogger(CLHashModel.class);

    @Self
    private SlingHttpServletRequest request;

    @OSGiService
    private HtmlLibraryManager htmlLibraryManager;

    @SlingObject
    private Resource resource;

    private String jsHash;
    private String cssHash;

    @PostConstruct
    protected void init() {
        log.info("==== CLHashModel INIT START ====");

        try {
            if (resource == null) {
                log.error("Resource is NULL");
                return;
            }

            PageManager pageManager = resource.getResourceResolver().adaptTo(PageManager.class);
            if (pageManager == null) {
                log.error("PageManager is NULL");
                return;
            }

            Page currentPage = pageManager.getContainingPage(resource);
            log.info("Current Page: {}", currentPage != null ? currentPage.getPath() : "NULL");

            if (currentPage == null) return;

            String[] categories = currentPage.getProperties().get("clientlibs", String[].class);
            log.info("Clientlib Categories: {}", categories != null ? Arrays.toString(categories) : "NULL");

            if (categories == null || categories.length == 0) {
                log.warn("No clientlib categories found");
                return;
            }

            String jsContent = getClientlibContent(categories, "js");
            log.info("JS Content Length: {}, {}", jsContent.length(), jsContent);

            this.jsHash = generateHash(jsContent);
            log.info("Generated JS Hash: {}", jsHash);

            String cssContent = getClientlibContent(categories, "css");
            log.info("CSS Content Length: {},{}", cssContent.length(),cssContent);

            this.cssHash = generateHash(cssContent);
            log.info("Generated CSS Hash: {}", cssHash);

        } catch (Exception e) {
            log.error("Exception in init()", e);
        }

        log.info("==== CLHashModel INIT END ====");
    }

    private String getClientlibContent(String[] categories, String type) throws Exception {
        log.info("Generating clientlib content for type: {}", type);

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Writer writer = new OutputStreamWriter(out, StandardCharsets.UTF_8);

        if ("js".equals(type)) {
            log.info("Calling writeJsInclude()");
            htmlLibraryManager.writeJsInclude(request, writer, categories);
        } else if ("css".equals(type)) {
            log.info("Calling writeCssInclude()");
            htmlLibraryManager.writeCssInclude(request, writer, categories);
        } else {
            log.warn("Unknown type: {}", type);
        }

        writer.flush();

        String output = out.toString();
        log.info("Generated HTML Output ({}): {}", type, output);

        return output;
    }

    private String generateHash(String content) throws Exception {
        log.info("Generating hash for content length: {}", content.length());

        MessageDigest digest = MessageDigest.getInstance("MD5");

        byte[] hashBytes = digest.digest(content.getBytes(StandardCharsets.UTF_8));

        StringBuilder hex = new StringBuilder();
        for (byte b : hashBytes) {
            hex.append(String.format("%02x", b));
        }

        String hash = hex.toString();
        log.info("Generated Hash: {}", hash);

        return hash;
    }

    public String getJsHash() {
        log.info("Returning JS Hash: {}", jsHash);
        return jsHash;
    }

    public String getCssHash() {
        log.info("Returning CSS Hash: {}", cssHash);
        return cssHash;
    }
}