package bank.management.model;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "signupthree")
public class SignupThree {

    @Id
    @Column(name = "formno")
    private String formno;

    private String accounttype;
    private String cardno;
    private String pin;
    private String facility;
}
