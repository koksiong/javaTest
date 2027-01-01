package com.java.controller;

import com.java.dao.Customer;
import com.java.dao.CustomerRepoService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.util.CollectionUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.ConstraintViolationException;
import jakarta.validation.constraints.NotBlank;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/1/customer")
@Validated
public class CustomerController {

	@Autowired
	private CustomerRepoService customerRepoService;

	@GetMapping(value = "/{id}")
	@ResponseBody
	public ResponseEntity<Customer> getCustomer(@PathVariable("id") @NotBlank String pId) {
		log.info("getCustomer by ID: {}", pId);
		long id = Long.parseLong(pId);
		Customer customer = customerRepoService.getCustomerById(id);
		if (customer == null) {
			log.info("no customer was found with ID {}", pId);
			return ResponseEntity.noContent().build();
		}

		return ResponseEntity.ok(customer);
	}

	@GetMapping(value = "/lastName/{lastName}")
	@ResponseBody
	public ResponseEntity<List<Customer>> getCustomerByLastName(@PathVariable("lastName") @NotBlank String lastName) {


		List<Customer> customers = customerRepoService.findCustomersByLastName(lastName);
		if (CollectionUtils.isEmpty(customers)) {

			return ResponseEntity.noContent().build();
		}

		return ResponseEntity.ok(customers);
	}

	@PostMapping("/")
	@ResponseBody
	public ResponseEntity<Customer> createCustomer(@RequestBody Customer newCustomer) {

		Customer customer = customerRepoService.createCustomerByFirstLastName(newCustomer.getFirstName(), newCustomer.getLastName());


		return ResponseEntity.ok(customer);
	}

	@PutMapping(value = "/")
	@ResponseBody
	public ResponseEntity<Customer> addOrUpdateCustomer(@RequestBody Customer pCustomer) {
		Customer customer = customerRepoService.updateOrCreateCustomer(pCustomer);
		return ResponseEntity.ok(customer);
	}

	@DeleteMapping(value = "/{id}")
	public ResponseEntity<String> deleteCustomerById(@PathVariable("id") String pId) {
		log.info("deleteCustomerById: {}", pId);
		long id = Long.parseLong(pId);
		Customer customer = customerRepoService.getCustomerById(id);
		if (customer == null) {
			log.info("no customer was found with ID {}", pId);
			return ResponseEntity.noContent().build();
		}

		customerRepoService.deleteCustomerById(id);
		return ResponseEntity.ok("Customer ID " + id + " is removed");
	}

	@ExceptionHandler({ConstraintViolationException.class, NumberFormatException.class})
	ResponseEntity<String> handleConstraintViolationException(Exception e) {
		return ResponseEntity.badRequest().body("Invalid customer request");
	}

}
