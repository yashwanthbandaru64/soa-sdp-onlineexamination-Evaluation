package com.klef.ms.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.klef.ms.entity.User;
import java.util.List;
import com.klef.ms.entity.Role;



@Repository
public interface UserRepository extends JpaRepository<User, Long> 
{
	
	//from User where email=?1 and password=?2 
	Optional<User> findByEmailAndPassword(String email ,String password);
	
	Optional<User> findByEmail(String email);
	
	List<User> findByRole(Role role);

}
