package Aden.FileServer.Service;

import java.sql.Timestamp;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;

import Aden.FileServer.DTO.SignInRequestDTO;
import Aden.FileServer.DTO.SignUpRequestDTO;
import Aden.FileServer.Entities.User;
import Aden.FileServer.Entities.UserMetaData;
import Aden.FileServer.Repository.UserRepository;

import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import java.util.Base64;

@Service
public class AuthService {

    @Autowired
    private UserRepository userRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Autowired
    private GoogleTokenVerifier googleTokenVerifier;

    public User signUp(SignUpRequestDTO signUpRequestDTO){
        UserMetaData userMetaData = new UserMetaData();
        userMetaData.setName(signUpRequestDTO.getName());
        userMetaData.setEmail(signUpRequestDTO.getEmail());
        userMetaData.setPassword(passwordEncoder.encode(signUpRequestDTO.getPassword()));
        userMetaData.setAge(signUpRequestDTO.getAge());
        userMetaData.setSex(signUpRequestDTO.getSex());
        userMetaData.setRace(signUpRequestDTO.getRace());
        userMetaData.setLastLogin(signUpRequestDTO.getLastLogin());
        userMetaData.setGoogleId(signUpRequestDTO.getGoogleId());
        userMetaData.setEncryptionKey(generateEncryptionKey());

        User user = new User();
        user.setUserInfo(userMetaData);


        return userRepository.save(user);
    }

    public Optional<User> signIn(SignInRequestDTO signInRequestDTO) {
        Optional<User> userOpt = userRepository.findByUserInfoEmail(signInRequestDTO.getEmail());

        if (userOpt.isPresent()) {
            User user = userOpt.get();

            if (passwordEncoder.matches(signInRequestDTO.getPassword(), user.getUserInfo().getPassword())) {
                user.getUserInfo().setLastLogin(new Timestamp(System.currentTimeMillis()));
                userRepository.save(user);
                return Optional.of(user);
            } else {
                System.out.println("Invalid email or password: " + signInRequestDTO.getEmail());
            }
        } else {
            System.out.println("Invalid email or password: " + signInRequestDTO.getEmail());
        }

        return Optional.empty();
    }

    public Optional<User> googleSignIn(String tokenString){
        try{

            GoogleIdToken idToken = googleTokenVerifier.verify(tokenString);

            if(idToken == null){
                return Optional.empty();
            }

            GoogleIdToken.Payload payload = idToken.getPayload();
            String email = payload.getEmail();
            String googleId = payload.getSubject();
            String name = (String) payload.get("name");

            Optional<User> userOpt = userRepository.findByUserInfoEmail(email);

            User user;
        if (userOpt.isEmpty()) {
            UserMetaData metadata = new UserMetaData();
            metadata.setEmail(email);
            metadata.setName(name);
            metadata.setPassword(passwordEncoder.encode("oauth2-" + email));
            metadata.setGoogleId(googleId);
            metadata.setLastLogin(new Timestamp(System.currentTimeMillis()));
            metadata.setEncryptionKey(generateEncryptionKey());

            user = new User();
            user.setUserInfo(metadata);

        } else {
            user = userOpt.get();
            UserMetaData userInfo = user.getUserInfo();

            if (userInfo.getGoogleId() == null || userInfo.getGoogleId().isBlank()) {
                userInfo.setGoogleId(googleId);
                
            } else {
                userInfo.setGoogleId(googleId);
            }
            if (userInfo.getName() == null || userInfo.getName().isBlank()) {
                userInfo.setName(name);
            }

            userInfo.setLastLogin(new Timestamp(System.currentTimeMillis()));
        }

        userRepository.saveAndFlush(user);

        return Optional.of(user);

        } catch (Exception e) {
            return Optional.empty();
        }

        
    }

    private String generateEncryptionKey() {
        try {
            KeyGenerator keyGen = KeyGenerator.getInstance("AES");
            keyGen.init(256);
            SecretKey key = keyGen.generateKey();
            return Base64.getEncoder().encodeToString(key.getEncoded());
        } catch (Exception e) {
            throw new RuntimeException("Failed to generate encryption key", e);
        }
    }

}