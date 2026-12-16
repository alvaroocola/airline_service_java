package com.airline.ticket.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "passengers", indexes = @Index(name = "ix_passenger_document", columnList = "document"))
public class PassengerJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** La clave foránea vive aquí. @ManyToOne es EAGER por defecto: se pone LAZY a propósito. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ticket_id")
    private TicketJpaEntity ticket;

    private int position;
    private String name;
    private String lastName;
    @Column(nullable = false, length = 40)
    private String document;
    private String typeOfDocument;

    protected PassengerJpaEntity() {
    }

    public PassengerJpaEntity(int position, String name, String lastName, String document, String typeOfDocument) {
        this.position = position;
        this.name = name;
        this.lastName = lastName;
        this.document = document;
        this.typeOfDocument = typeOfDocument;
    }

    void assignTo(TicketJpaEntity owner) { ticket = owner; }

    public String getName() { return name; }
    public String getLastName() { return lastName; }
    public String getDocument() { return document; }
    public String getTypeOfDocument() { return typeOfDocument; }
}
