package bg.tusofia.gamevault.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

/**
 * Game studio. 1:N with {@link Game}.
 */
@Entity
@Table(name = "developers")
@Getter
@Setter
@NoArgsConstructor
public class Developer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String name;

    @Column(length = 60)
    private String country;

    @Column(length = 255)
    private String website;

    @Column(name = "founded_year")
    private Integer foundedYear;

    @OneToMany(mappedBy = "developer")
    private List<Game> games = new ArrayList<>();
}
