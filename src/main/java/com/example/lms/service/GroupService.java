package com.example.lms.service;

import com.example.lms.dto.request.GroupRequest;
import com.example.lms.dto.response.GroupResponse;
import com.example.lms.entity.Group;
import com.example.lms.mapper.GroupMapper;
import com.example.lms.repository.GroupRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class GroupService {

    private final GroupRepository groupRepository;
    private final GroupMapper groupMapper;

    @Transactional
    public GroupResponse create(GroupRequest request) {
        if(groupRepository.existsByNameIgnoreCase(request.name())) {
            throw new IllegalArgumentException("Группа с названием " + request.name() + " уже существует" );
        }
        Group group = groupMapper.toEntity(request);
        Group saved =  groupRepository.save(group);
        log.info("Создана учебная группа '{}' (id={})", saved.getName(), saved.getId());
        return groupMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public GroupResponse getById(Long id) {
        return groupMapper.toResponse(findGroupOrThrow(id));
    }

    @Transactional(readOnly = true)
    public Page<GroupResponse> getAll(Pageable pageable) {
        return groupRepository.findAll(pageable)
                .map(groupMapper::toResponse);
    }

    @Transactional
    public GroupResponse update(Long id, GroupRequest request) {
        Group group = findGroupOrThrow(id);
        if(!group.getName().equalsIgnoreCase(request.name()) && groupRepository.existsByNameIgnoreCase(request.name())) {
            throw new IllegalArgumentException("Группа с названием " + request.name() + " уже существует");
        }
        groupMapper.updateEntity(request, group);
        log.info("Обновлена группа id={}, новое значение '{}'", id, group.getName());
        return groupMapper.toResponse(group);
    }

    @Transactional
    public void delete(Long id) {
        if(!groupRepository.existsById(id)) {
            throw new EntityNotFoundException("Группа с ID " + id + " не найдена");
        }
        groupRepository.deleteById(id);
        log.info("Удалена группа id={}", id);
    }

    private Group findGroupOrThrow(Long id) {
        return groupRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Группа с ID " + id + " не найдена"));
    }
}
