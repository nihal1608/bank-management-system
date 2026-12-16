package bank.management.model;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "Signuptwo")
public class SignupTwo {

    @Id
    @Column(name = "formno")
    private String formno;

    private String religion;
    private String category;
    private String income;
    private String education;
    private String occupation;
    private String pan;
    private String aadhar;
    private String scitizen;
    private String eaccount;
}
