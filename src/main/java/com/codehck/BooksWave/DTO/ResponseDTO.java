package com.codehck.BooksWave.DTO;

import com.codehck.BooksWave.Entities.*;
import org.springframework.cglib.core.Local;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Year;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class ResponseDTO {
    public record BookDTO(
            Integer id,
            String imagePath,
            LocalDate addedDay,
            String category,
            String title,
            BigDecimal price,
            Integer pageCount,
            PublisherDTO publisher,
            Year printYear,
            ImporterDTO importer,
            String status,
            LocalDateTime removedDate,
            String notes,
            List<WriterDTO> writers,
            LocalDateTime createdAt,
            LocalDateTime updatedAt,
            Integer createdBy,
            Integer updatedBy
    ) implements ResponseEntry
    {
        public static BookDTO toDTO(Book book){
            if (book==null) return null;
            return new BookDTO(book.getId(),
                    book.getImagePath(),
                    book.getAddedDay(),
                    book.getCategory(),
                    book.getTitle(),
                    book.getPrice(),
                    book.getPageCount(),
                    PublisherDTO.toDTO(book.getPublisher()),
                    book.getPrintYear(),
                    ImporterDTO.toDTO(book.getImporter()),
                    book.getStatus(),
                    book.getRemovedDate(),
                    book.getNotes(),
                    convert(book.getWriters()),
                    book.getCreatedAt(),
                    book.getUpdatedAt(),
                    (book.getCreatedByID()!=null)? book.getCreatedByID():null,
                    (book.getUpdatedByID()!=null)? book.getUpdatedByID():null);
        }
        public static List<WriterDTO> convert(Set<Writer> writers){
            List<WriterDTO> writerDTOS = new ArrayList<>();
            for (Writer w:writers){
                writerDTOS.add(WriterDTO.toDTO(w));
            }
            return writerDTOS;
        }
    }
    public record BorrowDTO(
            Integer id,
            Integer transactionId,
            Integer renewIndex,
            LocalDate dueDate,
            LocalDate returnedDate,
            LocalDateTime createdAt,
            LocalDateTime updatedAt,
            Integer createdBy,
            Integer updatedBy
    ) implements ResponseEntry
    {
        public static BorrowDTO toDTO(Borrow borrow){
            if (borrow==null) return null;
            return new BorrowDTO(
                    borrow.getId(),
                    borrow.getTransaction().getId(),
                    borrow.getRenewIndex(),
                    borrow.getDueDate(),
                    borrow.getReturnedDate(),
                    borrow.getCreatedAt(),
                    borrow.getUpdatedAt(),
                    (borrow.getCreatedByID()!=null)?borrow.getCreatedByID():null,
                    (borrow.getUpdatedByID()!=null)?borrow.getUpdatedByID():null
            );
        }
    }
    public record ImporterDTO(Integer id,
                              String name,
                              String notes,
                              LocalDateTime createdAt,
                              LocalDateTime updatedAt,
                              Integer CreatedByID,
                              Integer UpdatedByID,
                              boolean deleted) implements ResponseEntry
    {
        public static ImporterDTO toDTO(Importer importer){
            if (importer==null)return null;
            return new ImporterDTO(importer.getId(),
                    importer.getName(),
                    importer.getNotes(),
                    importer.getCreatedAt(),
                    importer.getUpdatedAt(),
                    (importer.getCreatedByID()!=null)?importer.getCreatedByID():null,
                    (importer.getUpdatedByID()!=null)?importer.getUpdatedByID():null,
                    importer.isDeleted());
        }
    }
    public record MemberDTO(
            Integer id,
            String imageUrl,
            boolean isTeacher,
            String schoolId,
            String name,
            String address,
            String mobileNo,
            String secretaryName,
            LocalDate leavedIn,
            MemberLevelDTO memberLevel,
            LocalDateTime createdAt,
            LocalDateTime updatedAt,
            Integer createdBy,
            Integer updatedBy
    ) implements ResponseEntry
    {
        public static MemberDTO toDTO(Member member){
            if (member==null)return null;
            return new MemberDTO(
                    member.getId(),
                    member.getImageUrl(),
                    member.getTeacher(),
                    member.getSchoolId(),
                    member.getName(),
                    member.getAddress(),
                    member.getMobileNo(),
                    member.getSecretaryName(),
                    member.getLeavedIn(),
                    MemberLevelDTO.toDTO(member.getMemberLevel()),
                    member.getCreatedAt(),
                    member.getUpdatedAt(),
                    (member.getCreatedByID()!=null)?member.getCreatedByID():null,
                    (member.getUpdatedByID()!=null)?member.getUpdatedByID():null
            );
        }
    }
    public record MemberLevelDTO(Integer id,
                                 String name,
                                 Integer MaxBorrowableBooks,
                                 Integer dueDateCount,
                                 boolean CanBorrowReadOnlyBooks,
                                 BigDecimal feeForDay,
                                 LocalDateTime createdAt,
                                 LocalDateTime updatedAt,
                                 Integer createdBy,
                                 Integer updatedBy,
                                 boolean deleted
                                 ) implements ResponseEntry
    {
        public static MemberLevelDTO toDTO(MemberLevel memberLevel)
        {
            if (memberLevel==null) return null;
            return new MemberLevelDTO(memberLevel.getId(),
                    memberLevel.getName(),
                    memberLevel.getMaxBooks(),
                    memberLevel.getDueDateCount(),
                    memberLevel.getBorrowReadOnly(),
                    memberLevel.getFeeForDay(),
                    memberLevel.getCreatedAt(),
                    memberLevel.getUpdatedAt(),
                    (memberLevel.getCreatedByID()!=null)?memberLevel.getCreatedByID():null,
                    (memberLevel.getUpdatedByID()!=null)?memberLevel.getUpdatedByID():null,
                    memberLevel.isDeleted());
        }
    }
    public record PublisherDTO(Integer id,
                               String imageURL,
                               String name,
                               String contactNo,
                               String email,
                               String notes,
                               LocalDateTime createdAt,
                               LocalDateTime updatedAt,
                               Integer createdBy,
                               Integer updatedBy,
                               boolean deleted
    ) implements ResponseEntry
    {
        public static PublisherDTO toDTO(Publisher publisher){
            if (publisher==null) return null;
            return new PublisherDTO(publisher.getId(),
                    publisher.getImageUrl(),
                    publisher.getName(),
                    publisher.getContactNo(),
                    publisher.getEmail(),
                    publisher.getNotes(),
                    publisher.getCreatedAt(),
                    publisher.getUpdatedAt(),
                    (publisher.getCreatedByID()!=null)?publisher.getCreatedByID():null,
                    (publisher.getUpdatedByID()!=null)?publisher.getUpdatedByID():null,
                    publisher.isDeleted());
        }
    }
    public record TransactionDTO(
            Integer id,
            MemberDTO member,
            BookDTO book,
            String status,
            BigDecimal feeForDay,
            Integer dueDateCount,
            BigDecimal totalFee,
            List<BorrowDTO> borrows,
            Integer activeBorrow,
            LocalDateTime createdAt,
            LocalDateTime updatedAt,
            Integer createdBy,
            Integer updatedBy
    ) implements ResponseEntry
    {
        public static TransactionDTO toDTO(Transaction transaction)
        {
            if (transaction==null) return null;
            return new TransactionDTO(transaction.getId(),
                    MemberDTO.toDTO(transaction.getMember()),
                    BookDTO.toDTO(transaction.getBook()),
                    transaction.getStatus(),
                    transaction.getFeeForDay(),
                    transaction.getDueDateCount(),
                    transaction.getTotalFee(),
                    convert(transaction.getBorrows()),
                    (transaction.getActiveBorrow()!=null)?transaction.getActiveBorrow().getId():null,
                    transaction.getCreatedAt(),
                    transaction.getUpdatedAt(),
                    (transaction.getCreatedByID()!=null)?transaction.getCreatedByID():null,
                    (transaction.getUpdatedByID()!=null)?transaction.getUpdatedByID():null
            );
        }
        private static List<BorrowDTO> convert(Set<Borrow> data){
            List<BorrowDTO> dtoList = new ArrayList<>();
            for(Borrow borrow:data){
                dtoList.add(BorrowDTO.toDTO(borrow));
            }
            return dtoList;
        }
    }
    public record UserDTO(
            Integer id,
            UserLevelDTO userLevel,
            String userName,
            LocalDateTime bannedUntil,
            LocalDateTime SuspendedAt,
            LocalDateTime LastLogin,
            String passwordHint,
            String recoveryEmail,
            LocalDateTime createdAt,
            LocalDateTime updatedAt,
            Integer createdBy,
            Integer updatedBy
    ) implements ResponseEntry
    {
        public static UserDTO toPublicDTO(User user){
            if (user==null)return null;
            return new UserDTO(user.getId(),
                    (user.getUserLevel()!=null) ? UserLevelDTO.toDTO(user.getUserLevel()):null,
                    user.getUsername(),
                    user.getBannedUntil(),
                    user.getSuspendedAt(),
                    user.getLastLogin(),
                    null,
                    null,
                    user.getCreatedAt(),
                    user.getUpdatedAt(),
                    (user.getCreatedByID()!=null)?user.getCreatedByID():null,
                    (user.getUpdatedByID()!=null)?user.getUpdatedByID():null);
        }
        public static UserDTO toPrivateDTO(User user){
            if (user==null)return null;
            return new UserDTO(user.getId(),
                    UserLevelDTO.toDTO(user.getUserLevel()),
                    user.getUsername(),
                    user.getBannedUntil(),
                    user.getSuspendedAt(),
                    user.getLastLogin(),
                    user.getPassHint(),
                    user.getRecoveryEmail(),
                    user.getCreatedAt(),
                    user.getUpdatedAt(),
                    (user.getCreatedByID()!=null)?user.getCreatedByID():null,
                    (user.getUpdatedByID()!=null)?user.getUpdatedByID():null);
        }
    }
    public record UserLevelDTO(Integer id,
                               String name,
                               String[] permissions,
                               boolean isAdmin,
                               LocalDateTime createdAt,
                               LocalDateTime updatedAt,
                               Integer createdBy,
                               Integer updatedBy,
                               boolean deleted
    ) implements ResponseEntry
    {
        public static UserLevelDTO toDTO(UserLevel userLevel)
        {
            if (userLevel==null) return null;
            return new UserLevelDTO(
                    userLevel.getId(),
                    userLevel.getName(),
                    BeanHolder.instance().userService.SplitPermissions(userLevel.getPermissions()),
                    userLevel.getAdmin(),
                    userLevel.getCreatedAt(),
                    userLevel.getUpdatedAt(),
                    (userLevel.getCreatedByID()!=null)?userLevel.getCreatedByID():null,
                    (userLevel.getUpdatedByID()!=null)?userLevel.getUpdatedByID():null,
                    userLevel.isDeleted()
            );
        }
    }
    public record WriterDTO(Integer id,
                            String imagePath,
                            String name,
                            String notes,
                            LocalDateTime createdAt,
                            LocalDateTime updatedAt,
                            Integer createdBy,
                            Integer updatedBy,
                            boolean deleted
    ) implements ResponseEntry
    {
        public static WriterDTO toDTO(Writer writer){
            if (writer==null) return null;
            return new WriterDTO(writer.getId(),
                    writer.getImagePath(),
                    writer.getName(),
                    writer.getNotes(),
                    writer.getCreatedAt(),
                    writer.getUpdatedAt(),
                    (writer.getCreatedByID()!=null)?writer.getCreatedByID():null,
                    (writer.getUpdatedByID()!=null)?writer.getUpdatedByID():null,
                    writer.isDeleted());
        }
    }

    public interface ResponseEntry{
    }
}
