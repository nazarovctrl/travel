package com.example.travelproject.core.model;

import com.example.travelproject.core.DataManager;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

@JsonTypeInfo(
        use = JsonTypeInfo.Id.NAME,
        include = JsonTypeInfo.As.PROPERTY,
        property = "type") // The field name in JSON
@JsonSubTypes({
        @JsonSubTypes.Type(value = SalesManager.class, name = "sales"),
        @JsonSubTypes.Type(value = ResearchManager.class, name = "research")
})

public abstract class Employee {
    private String name;
    private String id;
    public static int EMPLOYEES_NUM = 0;

    public Employee() {
        EMPLOYEES_NUM = DataManager.getEmployeesNumber();
    }

    public Employee(String name) {
        this.name = name;
        EMPLOYEES_NUM = DataManager.getEmployeesNumber();
        generateEmployeeID();
    }

    public String getName() {
        return name;
    }

    public void generateEmployeeID() {
        String prefix = "EM-";
        if (this instanceof ResearchManager) prefix = "RSR";
        else if (this instanceof SalesManager) prefix = "SLS";

        this.id = prefix + "-" + EMPLOYEES_NUM;
    }

    public void setName(String name) {
        this.name = name;
    }

    @JsonProperty("ID")
    public String getId() {
        return id;
    }

    @JsonProperty("ID")
    public void setId(String ID) {
        this.id = ID;
    }

    public String employeeType() {
        if (getId().startsWith("RSR")) return "Research";
        else if (getId().startsWith("SLS")) return "Sales";
        else return null;
    }

}
