package com.babel.employee;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest
@TestPropertySource(properties = {
		"app.security.user.username=test-user",
		"app.security.user.password=test-user-password",
		"app.security.admin.username=test-admin",
		"app.security.admin.password=test-admin-password"
})
class EmployeeManagementServiceApplicationTests {

	@Test
	void contextLoads() {
	}

}
