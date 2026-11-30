package com.learn.javacode.core.tool;


/**
 * 工具参数定义
 */
public class ToolParameter {

    private String name;
    private String description;

    private String type;

    private Boolean required;


    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public Boolean getRequired() {
        return required;
    }

    public void setRequired(Boolean required) {
        this.required = required;
    }
    public ToolParameter(String name, String description, String type, Boolean required) {
        this.name = name;
        this.description = description;
        this.type = type;
        this.required = required;
    }


}
