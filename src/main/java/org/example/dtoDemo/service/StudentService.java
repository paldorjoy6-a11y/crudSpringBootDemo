package org.example.dtoDemo.service;

import org.example.dtoDemo.dto.CreateStudentRequestDTO;
import org.example.dtoDemo.dto.CreateStudentResponseDto;
import org.example.dtoDemo.dto.UpdateStudentRequestDTO;
import org.example.dtoDemo.dto.UpdateStudentResponseDto;
import org.example.dtoDemo.entity.Student;
import org.example.dtoDemo.exception.DuplicateResourceException;
import org.example.dtoDemo.exception.ResourceNotFoundException;
import org.example.dtoDemo.repository.StudentRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class StudentService {
    private StudentRepository studentRepository;

    public StudentService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    public CreateStudentResponseDto createStudent(CreateStudentRequestDTO studentReqDto){
        Student student = mapToEntity(studentReqDto);

        if (emailExists(student)){
            throw new DuplicateResourceException("Student with email " + student.getEmail()
                    + " already exists");
        }

        Student studentResp = studentRepository.save(student);

        return mapToDto(studentResp);
   }

   public CreateStudentResponseDto getStudent(Long id){
      Student studentResp = studentRepository
              .findById(id)
              .orElseThrow(() ->
                      new ResourceNotFoundException("Student with id " + id + " not found"));
      return mapToDto(studentResp);
   }

   public List<CreateStudentResponseDto> getAllStudent(){
        List<Student> studentList = studentRepository.findByDeletedIsFalse();

        return studentList.stream()
                .map(this::mapToDto)
                .toList();
   }

   public UpdateStudentResponseDto updateStudent(Long id, UpdateStudentRequestDTO studentReq){
       Student existingStudent = studentRepository
               .findByIdAndDeletedIsFalse(id)
               .orElseThrow(() ->
                       new ResourceNotFoundException("Student with id " + id + " not found"));

       existingStudent.setName(studentReq.getName());
       existingStudent.setAge(studentReq.getAge());
       existingStudent.setRollNo(studentReq.getRollNo());
       existingStudent.setSubject(studentReq.getSubject());
       existingStudent.setDeleted(false);
       existingStudent.setUpdatedAt(LocalDateTime.now());

       Student savedStudent = studentRepository.save(existingStudent);

       return mapToUpdateDto(savedStudent);
   }

   public void deleteStudent(Long id){
        Student studentToBeDeleted = studentRepository
                .findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Student with id " + id + " not found"));
        studentRepository.delete(studentToBeDeleted);
   }

   public void deleteStudentSoftly(Long id){
       Student studentToBeDeleted = studentRepository
               .findByIdAndDeletedIsFalse(id)
               .orElseThrow(() ->
                       new ResourceNotFoundException("Student with id " + id + " not found"));


        studentToBeDeleted.setDeleted(true);
        studentRepository.save(studentToBeDeleted);
   }

   public Student mapToEntity(CreateStudentRequestDTO studentReqDTO){
        Student student = new Student();

        student.setName(studentReqDTO.getName());
        student.setAge(studentReqDTO.getAge());
        student.setEmail(studentReqDTO.getEmail());
        student.setRollNo(studentReqDTO.getRollNo());
        student.setSubject(studentReqDTO.getSubject());

       student.setCreatedAt(LocalDateTime.now());
       student.setUpdatedAt(LocalDateTime.now());

        student.setDeleted(false);

        return student;
   }

   public CreateStudentResponseDto mapToDto(Student student){
        CreateStudentResponseDto responseDto = new CreateStudentResponseDto();

        responseDto.setId(student.getId());
       responseDto.setName(student.getName());
       responseDto.setAge(student.getAge());
       responseDto.setEmail(student.getEmail());
       responseDto.setRollNo(student.getRollNo());
       responseDto.setSubject(student.getSubject());
       responseDto.setMessage("Student saved successfully");
       responseDto.setCreatedAt(student.getCreatedAt());
       responseDto.setUpdatedAt(student.getUpdatedAt());

       return responseDto;
   }

   private UpdateStudentResponseDto mapToUpdateDto(Student student){
       UpdateStudentResponseDto responseDto = new UpdateStudentResponseDto();

       responseDto.setId(student.getId());
       responseDto.setName(student.getName());
       responseDto.setAge(student.getAge());
       responseDto.setEmail(student.getEmail());
       responseDto.setRollNo(student.getRollNo());
       responseDto.setSubject(student.getSubject());
       responseDto.setMessage("Student updated successfully");
       responseDto.setUpdatedAt(student.getUpdatedAt());

       return responseDto;
   }
   private boolean emailExists(Student student){
       return studentRepository.existsByEmail(student.getEmail());
   }
}
