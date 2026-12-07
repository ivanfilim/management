package com.apress.crm.management;

import com.apress.crm.management.repository.CustomerRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webtestclient.autoconfigure.AutoConfigureWebTestClient;
import org.springframework.test.web.reactive.server.WebTestClient;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureWebTestClient
class ManagementApplicationTests {

	@Autowired
	private WebTestClient webTestClient;

	@Autowired
	private CustomerRepository customerRepository;

	@Test
	void shouldRetrieveCustomerDetails() {
	}

}
