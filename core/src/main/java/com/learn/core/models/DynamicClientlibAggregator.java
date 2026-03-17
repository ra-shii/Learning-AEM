package com.learn.core.models;

import com.adobe.granite.ui.clientlibs.HtmlLibraryManager;
import com.day.cq.wcm.api.Page;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.models.annotations.*;
import org.apache.sling.models.annotations.injectorspecific.*;

import javax.annotation.PostConstruct;
import java.io.StringWriter;
import java.util.*;

@Model(
        adaptables = SlingHttpServletRequest.class,
        defaultInjectionStrategy = DefaultInjectionStrategy.OPTIONAL
)
public class DynamicClientlibAggregator {
    @Self
    private SlingHttpServletRequest request;
    @OSGiService
    private HtmlLibraryManager htmlLibraryManager;
    @ScriptVariable
    private Page currentPage;
    private Set<String> categories;
    @PostConstruct
    protected void init() {
        categories = new LinkedHashSet<>();
        String[] libs = currentPage.getProperties().get("clientlibs", String[].class);
        if (libs != null) {
            for (String lib : libs) {
                if (lib != null && !lib.trim().isEmpty()) {
                    categories.add(lib.trim());
                }
            }
        }
        System.out.println("Dynamic clientlibs: " + categories);
    }

    public String renderIncludes() {
        try {
            StringWriter writer = new StringWriter();
            htmlLibraryManager.writeIncludes(
                    request,
                    writer,
                    categories.toArray(new String[0])
            );
            return writer.toString();

        } catch (Exception e) {
            return "";
        }
    }
    public String getLibsParam() {
        if (categories == null || categories.isEmpty()) {
            return "";
        }
        return String.join(",", categories);
    }

    public String getCssBundleUrl() {
        return "/bin/runtime-bundle?libs=" + getLibsParam() + "&type=css";
    }

    public String getJsBundleUrl() {
        return "/bin/runtime-bundle?libs=" + getLibsParam() + "&type=js";
    }
}