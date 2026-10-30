package com.example.playground;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.assertj.core.api.InstanceOfAssertFactories.type;

import org.junit.jupiter.api.Test;

import com.example.model.UserRecord.Person;
import com.example.model.UserRecord.User;
import com.example.service.UserService;
import com.example.model.UserRecord.Admin;

public class UserServiceTest {
	
	@Test
	void testGetPersonInfo() {
		Person user = new User(1, "John Doe", "john@example.com");
		Person admin = new Admin(2, "Jane Smith", "jane@example.com", "ALL");
		
		assertAll(
			    () -> assertThat(UserService.getPersonInfo(user))
			        .as("Regular user info")
			        .isEqualTo("User: John Doe(john@example.com)"),

			    () -> assertThat(UserService.getPersonInfo(admin))
			        .as("Admin user info")
			        .isEqualTo("Admin: Jane Smith(jane@example.com) with permissions: ALL")
			);
		
	}
	
	@Test 
	void testUpdateEmain() {
		Person user = new User(1, "John Doe", "john@example.com");
		Person admin = new Admin(2, "Jane Smith", "jane@example.com", "ALL");
		
		Person updatedUser = UserService.updateEmail(user, "john.doe@example.com");
		Person updatedAdmin = UserService.updateEmail(admin, "jane.smith@example.com");
		
		assertAll(
		    () -> assertThat(updatedUser)
		        .asInstanceOf(type(User.class))
		        .extracting(User::email)
		        .isEqualTo("john.doe@example.com"),

		    () -> assertThat(updatedAdmin)
		        .asInstanceOf(type(Admin.class))
		        .extracting(Admin::email)
		        .isEqualTo("jane.smith@example.com")
		);
		
		
	}
	
	
	
	

}
