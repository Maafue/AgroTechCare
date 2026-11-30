package by.morozmaksim.AgroTechCare;

import by.morozmaksim.AgroTechCare.client.Client;
import by.morozmaksim.AgroTechCare.client.ClientRepository;
import by.morozmaksim.AgroTechCare.client.ClientType;
import by.morozmaksim.AgroTechCare.config.TestConfig;
import by.morozmaksim.AgroTechCare.contract.Contract;
import by.morozmaksim.AgroTechCare.contract.ContractRepository;
import by.morozmaksim.AgroTechCare.contract.ContractType;
import by.morozmaksim.AgroTechCare.machine.*;
import by.morozmaksim.AgroTechCare.user.Role;
import by.morozmaksim.AgroTechCare.user.User;
import by.morozmaksim.AgroTechCare.user.UserRepository;
import by.morozmaksim.AgroTechCare.workorder.WorkOrder;
import by.morozmaksim.AgroTechCare.workorder.WorkOrderRepository;
import by.morozmaksim.AgroTechCare.workorder.WorkOrderStatus;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
@Import(TestConfig.class)
public class WorkOrderRepositoryTest {

    @Autowired
    private EntityManager entityManager;

    @Autowired
    private WorkOrderRepository workOrderRepository;

    @Autowired
    private ContractRepository contractRepository;

    @Autowired
    private ClientRepository clientRepository;

    @Autowired
    private MachineRepository machineRepository;

    @Autowired
    private MachineModelRepository machineModelRepository;

    @Autowired
    private BrandRepository brandRepository;

    @Autowired
    private UserRepository userRepository;

    @Test
    void shouldSaveWorkOrderWithContract() {
        Client client = new Client(ClientType.INDIVIDUAL, "client", "999");
        clientRepository.saveAndFlush(client);

        Brand brand = new Brand("brand");
        brandRepository.saveAndFlush(brand);

        MachineModel machineModel = new MachineModel("machine model", brand);
        machineModelRepository.saveAndFlush(machineModel);

        Machine machine = new Machine(
                machineModel,
                client,
                "serial number"
        );
        machineRepository.saveAndFlush(machine);

        Contract contract = new Contract(
                client,
                ContractType.SALE, "number");
        contract.setClient(client);
        contract.addMachine(machine);
        contractRepository.saveAndFlush(contract);

        User user = new User(
                "username",
                "hash",
                "lastname",
                "firstname",
                Role.CLIENT, true);
        user.setClient(client);
        userRepository.saveAndFlush(user);

        WorkOrder workOrder = new WorkOrder(
                machine,
                "ремонт машины",
                "Иванов",
                "Номер телефона",
                user,
                contract);
        workOrderRepository.saveAndFlush(workOrder);

        entityManager.clear();

        WorkOrder reloadedWorkOrder = workOrderRepository.findById(workOrder.getId()).orElseThrow();
        assertThat(reloadedWorkOrder.getStatus() == WorkOrderStatus.NEW).isTrue();
        assertThat(reloadedWorkOrder.getClient().equals(client)).isTrue();
        assertThat(reloadedWorkOrder.getCreatedBy().equals(user)).isTrue();
        assertThat(reloadedWorkOrder.getMachine().equals(machine)).isTrue();
        assertThat(reloadedWorkOrder.getContract().equals(contract)).isTrue();
    }

    @Test
    void shouldSaveWorkOrderWithoutContract() {

        Client client = new Client(ClientType.INDIVIDUAL, "client", "999");
        clientRepository.saveAndFlush(client);

        Brand brand = new Brand("brand");
        brandRepository.saveAndFlush(brand);

        MachineModel machineModel = new MachineModel("machine model", brand);
        machineModelRepository.saveAndFlush(machineModel);

        Machine machine = new Machine(
                machineModel,
                client,
                "serial number"
        );
        machineRepository.saveAndFlush(machine);

        User user = new User(
                "username",
                "hash",
                "lastname",
                "firstname",
                Role.CLIENT, true);
        user.setClient(client);
        userRepository.saveAndFlush(user);

        WorkOrder workOrder = new WorkOrder(
                machine,
                "ремонт машины",
                "Иванов",
                "Номер телефона",
                user);
        workOrderRepository.saveAndFlush(workOrder);

        entityManager.clear();

        WorkOrder reloadedWorkOrder = workOrderRepository.findById(workOrder.getId()).orElseThrow();

        assertThat(reloadedWorkOrder.getContract()).isEqualTo(null);
        assertThat(reloadedWorkOrder.getClient()).isEqualTo(client);
        assertThat(reloadedWorkOrder.getMachine()).isEqualTo(machine);
    }

    @Test
    void shouldRejectMachineOutsideContract() {
        Client client = new Client(ClientType.INDIVIDUAL, "client", "999");

        Brand brand = new Brand("brand");

        MachineModel machineModel = new MachineModel("machine model", brand);

        Machine machine = new Machine(
                machineModel,
                client,
                "serial number"
        );

        Contract contract = new Contract(
                client,
                ContractType.SALE, "number");
        contract.setClient(client);
        contract.addMachine(machine);

        User user = new User(
                "username",
                "hash",
                "lastname",
                "firstname",
                Role.CLIENT, true);
        user.setClient(client);

        Machine anotherMachine = new Machine(
                machineModel,
                client,
                "serial number 2"
        );
        assertThatThrownBy(() -> {
            WorkOrder workOrder = new WorkOrder(
                    anotherMachine,
                    "ремонт машины",
                    "Иванов",
                    "Номер телефона",
                    user,
                    contract);
        })
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Машина не входит в указанный договор");
    }

    @Test
    void shouldSaveWorkOrderWithCorrectNumber() {

        Client client = new Client(ClientType.INDIVIDUAL, "client", "999");
        clientRepository.saveAndFlush(client);

        Brand brand = new Brand("brand");
        brandRepository.saveAndFlush(brand);

        MachineModel machineModel = new MachineModel("machine model", brand);
        machineModelRepository.saveAndFlush(machineModel);

        Machine machine = new Machine(
                machineModel,
                client,
                "serial number"
        );
        machineRepository.saveAndFlush(machine);

        User user = new User(
                "username",
                "hash",
                "lastname",
                "firstname",
                Role.CLIENT, true);
        user.setClient(client);
        userRepository.saveAndFlush(user);

        WorkOrder workOrder = new WorkOrder(
                machine,
                "ремонт машины",
                "Иванов",
                "Номер телефона",
                user);
        workOrderRepository.saveAndFlush(workOrder);
        WorkOrder anotherWorkOrder = new WorkOrder(
                machine,
                "ремонт машины",
                "Иванов",
                "Номер телефона",
                user);
        workOrderRepository.saveAndFlush(anotherWorkOrder);

        entityManager.clear();

        WorkOrder reloadedWorkOrder = workOrderRepository.findById(workOrder.getId()).orElseThrow();
        WorkOrder reloadedAnotherWorkOrder = workOrderRepository.findById(anotherWorkOrder.getId()).orElseThrow();

        assertThat(reloadedWorkOrder.getNumber()).isEqualTo(getNumberForWorkOrder(reloadedWorkOrder.getId()));
        assertThat(reloadedAnotherWorkOrder.getNumber()).isEqualTo(getNumberForWorkOrder(reloadedAnotherWorkOrder.getId()));
    }

    @Test
    void shouldRejectClientRequestCreatedByManager() {
        Client client = new Client(ClientType.INDIVIDUAL, "client", "999");
        clientRepository.saveAndFlush(client);

        Brand brand = new Brand("brand");
        brandRepository.saveAndFlush(brand);

        MachineModel machineModel = new MachineModel("machine model", brand);
        machineModelRepository.saveAndFlush(machineModel);

        Machine machine = new Machine(
                machineModel,
                client,
                "serial number"
        );
        machineRepository.saveAndFlush(machine);

        User user = new User(
                "username",
                "hash",
                "lastname",
                "firstname",
                Role.MANAGER, true);
        userRepository.saveAndFlush(user);

        assertThatThrownBy(() -> {

            WorkOrder workOrder = new WorkOrder(
                    machine,
                    "ремонт машины",
                    "Иванов",
                    "Номер телефона",
                    user);
        })
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Автор не является представителем клиента");

    }

    @Test
    void shouldRejectMachineOwnedByAnotherClient() {
        Client client = new Client(ClientType.INDIVIDUAL, "client", "999");

        Brand brand = new Brand("brand");

        MachineModel machineModel = new MachineModel("machine model", brand);

        Machine machine = new Machine(
                machineModel,
                new Client(ClientType.INDIVIDUAL, "client", "999"),
                "serial number"
        );

        User user = new User(
                "username",
                "hash",
                "lastname",
                "firstname",
                Role.CLIENT, true);
        user.setClient(client);

        assertThatThrownBy(() -> {

            WorkOrder workOrder = new WorkOrder(
                    machine,
                    "ремонт машины",
                    "Иванов",
                    "Номер телефона",
                    user);
        })
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Выбранная машина не принадлежит клиенту, от имени которого подана заявка");

    }

    private String getNumberForWorkOrder(Long id) {
        return String.format("WO-%07d", id);
    }
}

