package com.julius.resame.service;

import org.springframework.stereotype.Service;

import com.julius.resame.model.AppUser;
import com.julius.resame.model.Bookable;
import com.julius.resame.model.Group;
import com.julius.resame.dto.BookableRequest;
import com.julius.resame.dto.BookableUpdateRequest;
import com.julius.resame.dto.BookableResponse;
import com.julius.resame.repository.BookableRepository;
import com.julius.resame.repository.GroupRepository;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class BookableService {
    private final BookableRepository bookableRepository;
    private final GroupRepository groupRepository;

    /**
     * VERIFY PERMISSIONS
     * @param currentUser
     */
    private void verifyPermissions(AppUser currentUser) {
        if(!currentUser.getRole().equals(AppUser.Role.ADMIN)){
            throw new IllegalArgumentException("Only ADMIN can manage bookables");
        }
    }

    /**
     * VERIFY IF BOOKABLE NAME NOT EXISTS (NAME IS UNIQUE)
     * @param bookableName
     */
    private void verifyBookableNameNotExists(String bookableName) {
        if(bookableRepository.findByName(bookableName).isPresent()) {
            throw new IllegalArgumentException("Bookable with name " + bookableName + " already exists");
        }
    }
    
    /***
     * CREATE BOOKABLE
     * @param bookableRequest
     * @param currentUser
     * @return
     */
    @Transactional
    public BookableResponse createBookable(BookableRequest bookableRequest, AppUser currentUser) {
        verifyPermissions(currentUser);
        verifyBookableNameNotExists(bookableRequest.getName());

        Bookable newBookable = new Bookable();
        newBookable.setName(bookableRequest.getName());
        newBookable.setDescription(bookableRequest.getDescription());
        newBookable.setQuantity(bookableRequest.getQuantity());
        Group group = groupRepository.findById(bookableRequest.getGroupId())
            .orElseThrow(() -> new IllegalArgumentException("Group with id " + bookableRequest.getGroupId() + " does not exist"));
        newBookable.setGroup(group);

        newBookable = bookableRepository.save(newBookable);

        return new BookableResponse(newBookable);
        
    }

    /**
     * UPDATE BOOKABLE
     * @param bookableId
     * @param bookableUpdateRequest
     * @param currentUser
     * @return
     */
    @Transactional
    public BookableResponse updateBookable(Long bookableId, BookableUpdateRequest bookableUpdateRequest, AppUser currentUser) {
        verifyPermissions(currentUser);

        Bookable bookableToUpdate = bookableRepository.findById(bookableId)
            .orElseThrow(() -> new IllegalArgumentException("Bookable Id " + bookableId + " doesn't exist"));

        if(bookableUpdateRequest.getName() != null && !bookableUpdateRequest.getName().equals(bookableToUpdate.getName())) {
            verifyBookableNameNotExists(bookableUpdateRequest.getName());
            bookableToUpdate.setName(bookableUpdateRequest.getName());
        }
        if(bookableUpdateRequest.getDescription() != null) {
            bookableToUpdate.setDescription(bookableUpdateRequest.getDescription());
        }
        if(bookableUpdateRequest.getQuantity() != null) {
            bookableToUpdate.setQuantity(bookableUpdateRequest.getQuantity());
        }
        if(bookableUpdateRequest.getGroupId() != null) {
            Group group = groupRepository.findById(bookableUpdateRequest.getGroupId())
                .orElseThrow(() -> new IllegalArgumentException("This group id " + bookableUpdateRequest.getGroupId() + " doesn't exist"));
            bookableToUpdate.setGroup(group);
        }
        
        Bookable bookableUpdate = bookableRepository.save(bookableToUpdate);
        return new BookableResponse(bookableUpdate);
    }
}
