package by.morozmaksim.AgroTechCare.workorder;

import by.morozmaksim.AgroTechCare.client.Client;
import by.morozmaksim.AgroTechCare.contract.Contract;
import by.morozmaksim.AgroTechCare.machine.Machine;
import by.morozmaksim.AgroTechCare.user.Role;
import by.morozmaksim.AgroTechCare.user.User;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "work_orders")
@Setter
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class WorkOrder {

    @Setter(AccessLevel.NONE)
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Setter(AccessLevel.NONE)
    @Column(name = "number", insertable = false, updatable = false)
    private String number;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "client_id", nullable = false)
    private Client client;

    @Setter(AccessLevel.NONE)
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "machine_id")
    private Machine machine;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "contract_id")
    private Contract contract;

    @Setter(AccessLevel.NONE)
    @Column(name = "status")
    @Enumerated(EnumType.STRING)
    private WorkOrderStatus status;

    @Column(name = "reason")
    private String reason;

    @Column(name = "place_of_work")
    private String placeOfWork;

    @Column(name = "contact_name")
    private String contactName;

    @Column(name = "contact_phone")
    private String contactPhone;

    @Column(name = "planned_date")
    private LocalDate plannedDate;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "created_by", nullable = false)
    private User createdBy;

    @Column(name = "created_at")
    @CreationTimestamp
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    @UpdateTimestamp
    private LocalDateTime updatedAt;

    @Version
    private int version;

    public WorkOrder(Machine machine, String reason,
                     String contactName, String contactPhone, User createdBy,
                     Contract contract) {
        if (contract != null && !contract.getMachines().contains(machine)) {
            throw new IllegalArgumentException("Машина не входит в указанный договор");
        }
        this.contract = contract;
        if (createdBy.getRole() != Role.CLIENT) {
            throw new IllegalArgumentException("Автор не является представителем клиента.");
        }
        this.status = WorkOrderStatus.NEW;
        if (!createdBy.getClient().equals(machine.getClient())) {
            throw new IllegalArgumentException("Выбранная машина не принадлежит клиенту, от имени которого подана заявка");
        }
        this.client = createdBy.getClient();
        this.createdBy = createdBy;
        this.machine = machine;
        this.reason = reason;
        this.contactName = contactName;
        this.contactPhone = contactPhone;
    }

    public WorkOrder(Machine machine, String reason,
                     String contactName, String contactPhone, User createdBy) {

        this(machine, reason, contactName, contactPhone, createdBy, null);
    }

}
