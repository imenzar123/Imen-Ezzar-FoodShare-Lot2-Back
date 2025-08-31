package com.FoodShare.Imen_Ezzar_FoodShare_Lot2_Back.security;



import com.FoodShare.Imen_Ezzar_FoodShare_Lot2_Back.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserDetailsServiceImpl implements UserDetailsService {
    private final UserRepository userRespository;
    @Override
    @Transactional
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        return userRespository.findByEmail(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"))
                ;
    }
}
