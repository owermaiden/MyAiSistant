package org.ower.MyAiSistant.service;

import org.ower.MyAiSistant.dto.UserDataRequest;
import org.ower.MyAiSistant.model.UserData;
import org.ower.MyAiSistant.repository.UserDataRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UserDataService {

    @Autowired
    private UserDataRepository userDataRepository;

    public UserData createUser(UserDataRequest request) {
        UserData userData = new UserData();
        userData.setName(request.name());
        userData.setDetails(request.details());
        userData.setUserPreferences(request.userPreferences());
        userData.setContextData(request.contextData());
        return userDataRepository.save(userData);
    }

    public Optional<UserData> getUserById(Long id) {
        return userDataRepository.findById(id);
    }

    public List<UserData> getAllUsers() {
        return userDataRepository.findAll();
    }

    public Optional<UserData> updateUser(Long id, UserDataRequest request) {
        return userDataRepository.findById(id).map(userData -> {
            userData.setName(request.name());
            userData.setDetails(request.details());
            userData.setUserPreferences(request.userPreferences());
            userData.setContextData(request.contextData());
            return userDataRepository.save(userData);
        });
    }

    public void deleteUser(Long id) {
        userDataRepository.deleteById(id);
    }
}

