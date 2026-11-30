package com.learn.javacode.core.tool;



import java.util.List;
import java.util.Map;

/**
 *
 * 工具基类
 */
public abstract class Tool {

    public String name;

    public String description;

    public Tool(String name, String description) {
        this.name = name;
        this.description = description;
    }

    /**
     * 执行工具
     * @param kwargs
     * @return
     */
    public abstract String run(Map<String, Object> kwargs);

    /**
     * 获取工具参数定义
     * @return
     */
    public abstract List<ToolParameter> get_parameters();

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
