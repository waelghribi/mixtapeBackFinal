package com.poulina.repository;

import com.poulina.model.Role;
import com.poulina.model.User;
import org.springframework.cache.annotation.CacheConfig;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.repository.PagingAndSortingRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@CacheConfig(cacheNames = "users")
public interface UserRepo extends PagingAndSortingRepository<User, Long> {

	@Caching(evict = { @CacheEvict(key = "#p0.id", condition = "#p0.id != null"),
			@CacheEvict(key = "#p0.username", condition = "#p0.username != null") })
	<S extends User> S save(S entity);

	Page<User> findAllByAuthoritiesNotInAndEnabledTrue(List<Role> authorities,
			Pageable pageable);

	Page<User> findAllByEnabledTrueAndAuthoritiesContaining(Role authority, Pageable pageable);

	Page<User> findAll(Specification<User> spec, Pageable pageable);

    @Cacheable
    Optional<User> findByEmail(String email);


    boolean existsByEmail(String email);

}
