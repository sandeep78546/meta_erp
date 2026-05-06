package uk.co.metaenterprices.api.domain.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.security.core.userdetails.UserDetails;
import uk.co.metaenterprices.api.domain.User;

public interface UserRepository extends JpaRepository<User, Long> {
    UserDetails findByUsername(String username);
    User findUserByUsername(String username);
    User findUserByIdAndActiveTrue(Long id);
    boolean existsUsersByUsername(String username);
    Page<User> findAllByActiveTrue(Pageable pageable);
    @Override
    Page<User> findAll(Pageable pageable);
}
