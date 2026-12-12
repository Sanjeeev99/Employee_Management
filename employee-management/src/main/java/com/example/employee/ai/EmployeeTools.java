package com.example.employee.ai;

import com.example.employee.entity.Employee;
import com.example.employee.exception.GuardrailViolationException;
import com.example.employee.service.DocumentRetrievalService;
import com.example.employee.service.EmployeeService;
import com.example.employee.service.GuardrailService;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;
@Component
public class EmployeeTools {
	
 private final	EmployeeService employeeService;
	private final DocumentRetrievalService documentRetrievalService;
	private final GuardrailService guardrailService;
	
public EmployeeTools(EmployeeService employeeService, DocumentRetrievalService documentRetrievalService, GuardrailService guardrailService) {
	this.employeeService = employeeService;
	this.documentRetrievalService= documentRetrievalService;
	this.guardrailService = guardrailService;
			
}

@Tool(description = "find an employee by their name and return their details.")
public String findEmployeeByName(@ToolParam(description = "Employee name", required = true) String name) {
	try {
		String currentUserRole = "ROLE_HR_ADMIN";
		guardrailService.validateToolCall("findEmployeeByName", name, currentUserRole);
	    Optional<Employee> employee = employeeService.findEmployeeByName(name);
	   if(employee.isPresent()) {
		   Employee e = employee.get();
		   return "Employee found. Name:" + e.getName()
		   +", Email:"+e.getEmail()+", salary:"+e.getSalary();
		   
	   }else {
		   return "no employee found";
	   }
	
	
	}
	catch(GuardrailViolationException ge) {
		return "Error executing employee function:"+ ge.getMessage();	}
	

	
}

@Tool(description = "find  employees whos salary is greater than the entered value")
public String getEmployeesWithSalaryGreaterThan(@ToolParam(description="Minimum salary", required = true) Double salary) {
	try {
		String currentUserRole = "ROLE_HR_ADMIN";
		guardrailService.validateToolCall("getEmployeeWithSalaryGreaterThan", salary, currentUserRole);
		List<Employee> employee = employeeService.getEmployeesWithSalaryGreaterThan(salary);
		if(employee.size()==0) {
			return "no employee found.";
		}
		StringBuilder result = new StringBuilder();
		for(Employee e : employee) {
			result.append("name: ").append(e.getName()).append("Email: ")
			.append(e.getEmail()).append("salary:").append(e.getSalary());
		}
		return result.toString();
		
		
	}
	catch(GuardrailViolationException ge) {
		return "error in employee function;" + ge.getMessage();	
		}
}


@Tool(description = "search company policies, HR handbooks, leave rules, and internal documents.")
public String searchCompanyDocuments(@ToolParam(description="the policy or document topic to search for", required = true) String query) {
	try {
		String currentUserRole ="ROLE_HR_ADMIN";
		guardrailService.validateToolCall("searchCompanyDocuments", query, currentUserRole);
	   var chunks=documentRetrievalService.search(query);
	   if(chunks.isEmpty()) {
		   return "no relevant company documents found";
	   }
	   StringBuilder result = new StringBuilder();
	   for(Map<String, Object> chunk : chunks) {
		   result.append("document:").append(chunk.get("document_name"))
		   .append("page ").append(chunk.get("page_number")).append("):")
		   .append(chunk.get("content")).append("\n");
	   }
	   return result.toString();
	   
	}catch (GuardrailViolationException ge) {
		return "Error executing employee function: "+ge.getMessage();
	}
	
}



}
