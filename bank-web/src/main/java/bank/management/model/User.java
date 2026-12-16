package bank.management.model;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "login")
public class User {

    @Id
    @Column(name = "card_number")
    private String cardNumber;

    @Column(name = "formno")
    private String formno;

    @Column(name = "pin")
    private String pin;
}