package com.nebenprojekt.backend.benutzer;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface AppUserRepository extends JpaRepository<AppUser, Long> {

    /** Lädt Rolle und Rechte gleich mit, sie werden für den Login gebraucht. */
    @EntityGraph(attributePaths = {"role", "role.permissions"})
    Optional<AppUser> findByEmail(String email);

    @Query("select u from AppUser u join fetch u.role order by u.name")
    List<AppUser> findAllWithRole();
}
