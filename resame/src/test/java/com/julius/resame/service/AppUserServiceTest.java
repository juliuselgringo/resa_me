package com.julius.resame.service;

import com.julius.resame.model.AppUser;
import com.julius.resame.model.Book;
import com.julius.resame.repository.AppUserRepository;
import com.julius.resame.repository.BookRepository;
import com.julius.resame.dto.AppUserRequest;
import com.julius.resame.dto.AppUserResponse;
import com.julius.resame.dto.AppUserUpdateRequest;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;

import java.util.Optional;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@SpringBootTest 
public class AppUserServiceTest {

    @Autowired 
    private AppUserService appUserService;

    @MockBean
    private AppUserRepository appUserRepository;

    @MockBean 
    private  BookRepository bookRepository;

    @Test 
    public void testCreateUser_ShouldThrowIfEmailExists() {
        // Arrange
        AppUser existingUser = new AppUser();
        existingUser.setEmail("test@example.com");

        AppUser newUser = new AppUser();
        newUser.setEmail("test@example.com");
        AppUserRequest appUserRequest = new AppUserRequest();
        appUserRequest.setEmail(newUser.getEmail());
        appUserRequest.setPassword("password123");
        appUserRequest.setRole(AppUser.Role.USER);

        // Mock le repository pour simuler l'existence de l'utilisateur
        when(appUserRepository.findByEmail("test@example.com"))
            .thenReturn(Optional.of(existingUser));

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> appUserService.createUser(appUserRequest));
    }

    @Test
    public void testCreateUser_ShouldHashPasswordAndSave() {
        // Arrange
        AppUser newUser = new AppUser();
        newUser.setEmail("new@example.com");
        newUser.setPassword("rawPassword");

        AppUserRequest appUserRequest = new AppUserRequest();
        appUserRequest.setEmail(newUser.getEmail());
        appUserRequest.setPassword(newUser.getPassword());
        appUserRequest.setRole(AppUser.Role.USER);

        // Mock le repository pour simuler l'absence de l'utilisateur
        when(appUserRepository.findByEmail("new@example.com"))
            .thenReturn(Optional.empty());
        when(appUserRepository.save(any(AppUser.class)))
            .thenReturn(newUser);

        // Act
        AppUserResponse created = appUserService.createUser(appUserRequest);
        
        // Assert
        assertNotNull(created);

        // Créer un "capteur" d'argument
        ArgumentCaptor<AppUser> captor = ArgumentCaptor.forClass(AppUser.class);
        // Vérifier que save a été appelé, et capturer l'argument
        verify(appUserRepository).save(captor.capture());
        // Récupérer l'entité qui a été sauvegardée
        AppUser savedUser = captor.getValue();
        
        assertNotEquals("rawPassword", savedUser.getPassword()); // Vérifie que c'est hashé
        assertTrue(savedUser.getPassword().startsWith("$2")); // hash BCrypt commence par $2
        verify(appUserRepository, times(1)).save(captor.getValue()); // Vérifie que la méthode save est appelé 1 fois avec newUser
    }

    @Test
    public void testVerifyAccess_ShouldThrowIfInsufficientPermissions() {
        // Arrange
        Long userId = 1L;
        AppUser existingUser = new AppUser();
        existingUser.setUserId(userId);

        AppUserUpdateRequest updateRequest = new AppUserUpdateRequest();

        AppUser currentUser = new AppUser();
        currentUser.setUserId(2L);  // ← Différent de userId
        currentUser.setRole(AppUser.Role.USER);  // ← Pas ADMIN !

        // Mock
        when(appUserRepository.findById(userId))
            .thenReturn(Optional.of(existingUser));

        // Act & Assert
        assertThrows(IllegalArgumentException.class,
            () -> appUserService.updateUser(userId, updateRequest, currentUser));
    }

    @Test
    public void testUpdateUser_ShouldSucceedIfAccessValid() {
        // Arrange
        Long userId = 1L;

        AppUser existingUser = new AppUser();
        existingUser.setUserId(1L);
        existingUser.setEmail("user@test.com");

        AppUser currentUser = new AppUser();
        currentUser.setUserId(1L);  // ← Même user
        currentUser.setRole(AppUser.Role.USER);

        AppUserUpdateRequest updateRequest = new AppUserUpdateRequest();
        updateRequest.setEmail("updated@test.com");

        // Mock le repository
        when(appUserRepository.findById(userId))
            .thenReturn(Optional.of(existingUser));

        when(appUserRepository.save(any(AppUser.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        AppUserResponse result = appUserService.updateUser(userId, updateRequest, currentUser);

        // Assert
        assertEquals("updated@test.com", result.getEmail());
        verify(appUserRepository, times(1)).save(any(AppUser.class));
    }

    @Test 
    public void testDeleteUser_ShouldReassignBooksToAnonymousUser() {
        // Arrange
        Long userId = 1L;
        AppUser targetUser = new AppUser();
        targetUser.setUserId(1L);  // ← Même ID
        AppUser currentUser = new AppUser();
        currentUser.setUserId(1L);  // ← Même user
        currentUser.setRole(AppUser.Role.USER);

        Book book = new Book();
        book.setUser(targetUser);
        List<Book> userBooks = List.of(book);

        // Mock
        when(appUserRepository.findByEmail("deleted+user@resame.com"))
            .thenReturn(Optional.empty());
        when(bookRepository.findByUserUserId(userId))
            .thenReturn(userBooks);
        when(appUserRepository.save(any(AppUser.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        appUserService.deleteUser(userId, currentUser);

        // Assert
        // Vérifie création anonymous user
        verify(appUserRepository, times(1)).findByEmail("deleted+user@resame.com");
        verify(appUserRepository,times(1)).save(any(AppUser.class));

        // Vérifie la reassignation du book à anonymous user
        assertEquals("deleted+user@resame.com", book.getUser().getEmail());

    }

    @Test
    public void testDeleteUser_ShouldUseExistingAnonymousUser() {
        // Arrange
        Long userId = 1L;
        AppUser targetUser = new AppUser();
        targetUser.setUserId(userId);
        AppUser currentUser = new AppUser();
        currentUser.setUserId(userId);
        currentUser.setRole(AppUser.Role.USER);

        Book book = new Book();
        book.setUser(targetUser);
        List<Book> userBooks = List.of(book);

        AppUser anonymousUser = new AppUser();
        anonymousUser.setEmail("deleted+user@resame.com");

        // Mock : L'utilisateur anonyme existe déjà
        when(appUserRepository.findByEmail("deleted+user@resame.com"))
            .thenReturn(Optional.of(anonymousUser));
        when(bookRepository.findByUserUserId(userId))
            .thenReturn(userBooks);

        // Act
        appUserService.deleteUser(userId, currentUser);

        // Assert
        verify(appUserRepository, times(1)).findByEmail("deleted+user@resame.com");
        verify(appUserRepository, never()).save(any(AppUser.class)); // ← Pas de création
        assertEquals("deleted+user@resame.com", book.getUser().getEmail());
    }
    
}
