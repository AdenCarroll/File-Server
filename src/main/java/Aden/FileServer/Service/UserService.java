package Aden.FileServer.Service;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import Aden.FileServer.DTO.EditUserInfoRequest;
import Aden.FileServer.DTO.PasswordChangeRequestDTO;
import Aden.FileServer.Entities.User;
import Aden.FileServer.Entities.UserMetaData;
import Aden.FileServer.Repository.UserRepository;
import jakarta.transaction.Transactional;

import org.springframework.security.crypto.password.PasswordEncoder;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository; 

    @Autowired
    private PasswordEncoder passwordEncoder;

    public Optional<User> getUserById(Long id) {
        return userRepository.findById(id); 
    }

    public Optional<User> updateUserInfo(EditUserInfoRequest editUserInfoRequest){

        String email = SecurityContextHolder.getContext().getAuthentication().getName();

        Optional<User> userOpt = userRepository.findByUserInfoEmail(email);
        if(userOpt.isEmpty()){
            System.out.println("Invalid id");
            return Optional.empty();
        }

        User user = userOpt.get();
        UserMetaData userMetaData = user.getUserInfo();

        userMetaData.setName(editUserInfoRequest.getName());
        userMetaData.setEmail(editUserInfoRequest.getEmail());
        userMetaData.setAge(editUserInfoRequest.getAge());
        userMetaData.setSex(editUserInfoRequest.getSex());
        userMetaData.setRace(editUserInfoRequest.getRace());

        user.setUserInfo(userMetaData);
        User updatedUser = userRepository.save(user);

        return Optional.of(updatedUser);
    }

    @Transactional
    public Optional<User> updatePassword(PasswordChangeRequestDTO passwordChangeRequestDTO){

        Optional<User> userOpt = userRepository.findById(passwordChangeRequestDTO.getId());

        if(userOpt.isEmpty()){
            System.out.println("Invalid");
            return Optional.empty();
        }
        User user = userOpt.get();

        if (passwordEncoder.matches(passwordChangeRequestDTO.getCurrentPassword(), user.getUserInfo().getPassword())) {
                UserMetaData userMetaData = user.getUserInfo();
                userMetaData.setPassword(passwordEncoder.encode(passwordChangeRequestDTO.getNewPassword()));
                user.setUserInfo(userMetaData);
            }
            else{
                System.out.println("Incorrect Current Password");
                return Optional.empty();
            }

        User updatedUser = userRepository.save(user);
        return Optional.of(updatedUser);
    }
}