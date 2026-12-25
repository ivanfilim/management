package com.apress.crm.management.service;

import com.apress.crm.management.model.Address;
import com.apress.crm.management.model.Communication;
import com.apress.crm.management.model.Company;
import com.apress.crm.management.model.Customer;
import com.apress.crm.management.model.CustomerDetailsDTO;
import com.apress.crm.management.repository.AddressRepository;
import com.apress.crm.management.repository.CommunicationRepository;
import com.apress.crm.management.repository.CompanyRepository;
import com.apress.crm.management.repository.CustomerRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.List;
import java.util.UUID;

@Service
public class ManagementService {

    private final TransactionTemplate transactionTemplate;

    private final CustomerRepository customerRepository;
    private final AddressRepository addressRepository;
    private final CommunicationRepository communicationRepository;
    private final CompanyRepository companyRepository;

    public ManagementService(TransactionTemplate transactionTemplate,
                             CustomerRepository customerRepository,
                             AddressRepository addressRepository,
                             CommunicationRepository communicationRepository,
                             CompanyRepository companyRepository) {
        this.transactionTemplate = transactionTemplate;
        this.customerRepository = customerRepository;
        this.addressRepository = addressRepository;
        this.communicationRepository = communicationRepository;
        this.companyRepository = companyRepository;
    }

    @Transactional
    public CustomerDetailsDTO createCustomerWithDetails(Customer customer,
                                                        Company company,
                                                        Address address,
                                                        Communication communication) {
        // We save a company first to ensure it has a generated ID
        Company savedCompany = this.companyRepository.save(company);

        // Update customer with saved company
        customer.setCompany(savedCompany);

        // We assume ID is generated if null. JPA usually ignores set ID for generated strategy unless we merge.
        Customer customerToSave = new Customer(
                null,
                customer.getFirstName(),
                customer.getLastName(),
                customer.getJobTitle(),
                customer.getEmail(),
                customer.getPhone(),
                savedCompany
        );

        Customer savedCustomer = this.customerRepository.save(customerToSave);

        // Coordination of multiple repository calls within a single transaction
        Address addressToSave = new Address(
                null,
                savedCustomer,
                address.getStreet(),
                address.getCity(),
                address.getState(),
                address.getZip()
        );
        Address savedAddress = this.addressRepository.save(addressToSave);

        Communication communicationToSave = new Communication(
                null,
                savedCustomer,
                communication.getCommunicationType(),
                communication.getCommunicationValue()
        );
        Communication savedCommunication = this.communicationRepository.save(communicationToSave);

        return new CustomerDetailsDTO(
                savedCustomer,
                savedCompany,
                List.of(savedAddress),
                List.of(savedCommunication)
        );
    }

    @Transactional(readOnly = true)
    public CustomerDetailsDTO getCustomerDetails(UUID customerId) {
        final Customer customer = this.customerRepository.findById(customerId).orElse(null);
        if (customer == null) {
            return null;
        }

        // Company is accessible via the entity relationship
        final Company company = customer.getCompany();

        final List<Address> addresses = this.addressRepository.findByCustomerCustomerId(customerId)
                .stream()
                .toList();

        final List<Communication> communications = this.communicationRepository.findByCustomerCustomerId(customerId)
                .stream()
                .toList();

        return new CustomerDetailsDTO(customer, company, addresses, communications);
    }

    public Page<Customer> getCustomersByCompany(UUID companyId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("lastName").ascending());
        return customerRepository.findByCompanyCompanyId(companyId, pageable);
    }

    public Customer saveCustomerSafely(Customer customer) {
        return transactionTemplate.execute(status -> {
            try {
                return customerRepository.save(customer);
            } catch (Exception e) {
                status.setRollbackOnly();
                throw e;
            }
        });
    }

    @Transactional(isolation = Isolation.SERIALIZABLE)
    public void updateCustomerEmail(UUID customerId, String newEmail) {
        // ... read and update logic ...
    }
}
