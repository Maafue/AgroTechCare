CREATE TABLE work_orders
(
    id            bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    number        VARCHAR(22) GENERATED ALWAYS AS (
        'WO-' || LPAD(id::TEXT, GREATEST(7, LENGTH(id::TEXT)), '0')
        ) STORED
        CONSTRAINT uq_work_orders_number UNIQUE,
    client_id     bigint    NOT NULL REFERENCES clients (id),
    machine_id    bigint    NOT NULL REFERENCES machines (id),
    contract_id   bigint REFERENCES contracts (id),
    status        varchar   NOT NULL
        CONSTRAINT chk_work_orders_status CHECK ( status IN ('NEW', 'ACCEPTED', 'ASSIGNED', 'IN_PROGRESS',
                                                             'WAITING_PARTS', 'DONE', 'CLOSED',
                                                             'CANCELLED', 'REJECTED') ),
    reason        varchar   NOT NULL,
    place_of_work varchar,
    contact_name  varchar   NOT NULL,
    contact_phone varchar   NOT NULL,
    planned_date  date,
    created_by    bigint    NOT NULL REFERENCES users (id),
    created_at    timestamptz NOT NULL,
    updated_at    timestamptz NOT NULL,
    version int
);
CREATE INDEX idx_work_orders_client_id on work_orders(client_id);
CREATE INDEX idx_work_orders_machine_id on work_orders(machine_id);
CREATE INDEX idx_work_orders_contract_id on work_orders(contract_id);
