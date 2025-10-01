package org.inkasalud.entity.bean;

import jakarta.persistence.*;
import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Entity
@Table(name = "usuarios")
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String username;

    @Column(nullable = false)
    private String password;

    @Column(nullable = false)
    private String rol;

    @OneToOne(mappedBy = "usuario", fetch = FetchType.LAZY,
              cascade = CascadeType.ALL, optional = false)
    @ToString.Exclude     
    @EqualsAndHashCode.Exclude
    private Farmaceutico farmaceutico;
}
