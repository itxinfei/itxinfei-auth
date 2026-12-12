package com.itxinfei.auth.demo.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/*
 * 配置属性类，用于封装接口文档相关属性，从配置文件读取信息封装成当前对象。
 * （Boot 4 下 Lombok 需显式 annotationProcessorPath，教学示例直接手写 getter/setter）
 */

@ConfigurationProperties(prefix = "itxinfei-auth.swagger")
public class SwaggerProperties {
    private String title = "在线文档"; //标题
    private String group = ""; //自定义组名
    private String description = "在线文档"; //描述
    private String version = "1.0"; //版本
    private Contact contact = new Contact(); //联系人
    private String basePackage = "com.itxinfei.auth"; //swagger会解析的包路径
    private List<String> basePath = new ArrayList<>(); //swagger会解析的url规则
    private List<String> excludePath = new ArrayList<>();//在basePath基础上需要排除的url规则
    private Map<String, DocketInfo> docket = new LinkedHashMap<>(); //分组文档

    public String getGroup() {
        if (group == null || "".equals(group)) {
            return title;
        }
        return group;
    }
    public void setGroup(String group) { this.group = group; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getVersion() { return version; }
    public void setVersion(String version) { this.version = version; }
    public Contact getContact() { return contact; }
    public void setContact(Contact contact) { this.contact = contact; }
    public String getBasePackage() { return basePackage; }
    public void setBasePackage(String basePackage) { this.basePackage = basePackage; }
    public List<String> getBasePath() { return basePath; }
    public void setBasePath(List<String> basePath) { this.basePath = basePath; }
    public List<String> getExcludePath() { return excludePath; }
    public void setExcludePath(List<String> excludePath) { this.excludePath = excludePath; }
    public Map<String, DocketInfo> getDocket() { return docket; }
    public void setDocket(Map<String, DocketInfo> docket) { this.docket = docket; }

    public static class DocketInfo {
        private String title = "在线文档"; //标题
        private String group = ""; //自定义组名
        private String description = "在线文档"; //描述
        private String version = "1.0"; //版本
        private Contact contact = new Contact(); //联系人
        private String basePackage = ""; //swagger会解析的包路径
        private List<String> basePath = new ArrayList<>(); //swagger会解析的url规则
        private List<String> excludePath = new ArrayList<>();//在basePath基础上需要排除的url

        public String getGroup() {
            if (group == null || "".equals(group)) {
                return title;
            }
            return group;
        }
        public void setGroup(String group) { this.group = group; }

        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
        public String getVersion() { return version; }
        public void setVersion(String version) { this.version = version; }
        public Contact getContact() { return contact; }
        public void setContact(Contact contact) { this.contact = contact; }
        public String getBasePackage() { return basePackage; }
        public void setBasePackage(String basePackage) { this.basePackage = basePackage; }
        public List<String> getBasePath() { return basePath; }
        public void setBasePath(List<String> basePath) { this.basePath = basePath; }
        public List<String> getExcludePath() { return excludePath; }
        public void setExcludePath(List<String> excludePath) { this.excludePath = excludePath; }
    }

    public static class Contact {
        private String name = "itxinfei-auth"; //联系人
        private String url = ""; //联系人url
        private String email = ""; //联系人email

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getUrl() { return url; }
        public void setUrl(String url) { this.url = url; }
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
    }
}
