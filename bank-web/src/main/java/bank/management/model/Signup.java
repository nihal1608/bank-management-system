package bank.management.model;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "signup")
public class Signup {

    @Id
    @Column(name = "formno")
    private String formno;

    private String name;
    private String fname;
    private String dob;
    private String gender;
    private String email;
    private String marital;
    private String address;
    private String city;
    private String pincode;
    private String state;
}
