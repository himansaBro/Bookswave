
class Writer {
  constructor(id, imagePath, name, notes) {
    this.id = id;
    this.imagePath = imagePath;
    this.name = name;
    this.notes = notes;
  }

  static fromJson(json) {
    return new Writer(json.id, json.imagePath, json.name, json.notes);
  }
}

class UserLevel {
  constructor(id, name, permissions, isAdmin) {
    this.id = id;
    this.name = name;
    this.permissions = permissions;
    this.isAdmin = isAdmin;
  }

  static fromJson(json) {
    return new UserLevel(
      json.id,
      json.name,
      json.permissions,
      json.isAdmin
    );
  }
}

class UserUpdate {
  constructor(userLevel, username, password, passHint, recoveryEmail) {
    this.userLevel = userLevel;
    this.username = username;
    this.password = password;
    this.passHint = passHint;
    this.recoveryEmail = recoveryEmail;
  }

  static fromJson(json) {
    return new UserUpdate(
      json.userLevel,
      json.username,
      json.password,
      json.passHint,
      json.recoveryEmail
    );
  }
}

class Publisher {
  constructor(id, imageUrl, name, contactNo, email, notes) {
    this.id = id;
    this.imageUrl = imageUrl;
    this.name = name;
    this.contactNo = contactNo;
    this.email = email;
    this.notes = notes;
  }

  static fromJson(json) {
    return new Publisher(
      json.id,
      json.ImageUrl,
      json.name,
      json.contactNo,
      json.email,
      json.notes
    );
  }
}

class Member {
  constructor(id, imageUrl, isTeacher, schoolId, name, address, mobileNo, secretaryName, memberLevel) {
    this.id = id;
    this.imageUrl = imageUrl;
    this.isTeacher = isTeacher;
    this.schoolId = schoolId;
    this.name = name;
    this.address = address;
    this.mobileNo = mobileNo;
    this.secretaryName = secretaryName;
    this.memberLevel = memberLevel;
  }

  static fromJson(json) {
    return new Member(
      json.id,
      json.ImageUrl,
      json.isTeacher,
      json.schoolId,
      json.name,
      json.address,
      json.mobileNo,
      json.secretaryName,
      json.memberLevel
    );
  }
}

class Importer {
  constructor(id, name, notes) {
    this.id = id;
    this.name = name;
    this.notes = notes;
  }

  static fromJson(json) {
    return new Importer(json.id, json.name, json.notes);
  }
}

class Book {
  constructor(id, imagePath, addedDay, category, title, price, pageCount, publisher, printYear, importer, notes, writers) {
    this.id = id;
    this.imagePath = imagePath;
    this.addedDay = addedDay;
    this.category = category;
    this.title = title;
    this.price = price;
    this.pageCount = pageCount;
    this.publisher = publisher;
    this.printYear = printYear;
    this.importer = importer;
    this.notes = notes;
    this.writers = writers;
  }

  static fromJson(json) {
    return new Book(
      json.id,
      json.imagePath,
      json.addedDay,
      json.category,
      json.title,
      json.price,
      json.pageCount,
      json.publisher,
      json.printYear,
      json.importer,
      json.notes,
      json.writers
    );
  }
}

class AccountUpdate {
  constructor(AluthPass, username, password, passHint, recoveryEmail) {
    this.AluthPass = AluthPass;
    this.username = username;
    this.password = password;
    this.passHint = passHint;
    this.recoveryEmail = recoveryEmail;
  }

  static fromJson(json) {
    return new AccountUpdate(
      json.AluthPass,
      json.username,
      json.password,
      json.passHint,
      json.recoveryEmail
    );
  }
}

class LoginRequest {
  constructor(userName, password) {
    this.userName = userName;
    this.password = password;
  }

  static fromJson(json) {
    return new LoginRequest(json.userName, json.password);
  }
}

class MemberLevel {
  constructor(id, name, MaxBorrowableBooks, DueDateCount, BorrowReadOnly, feeForDay) {
    this.id = id;
    this.name = name;
    this.MaxBorrowableBooks = MaxBorrowableBooks;
    this.DueDateCount = DueDateCount;
    this.BorrowReadOnly = BorrowReadOnly;
    this.feeForDay = feeForDay;
  }

  static fromJson(json) {
    return new MemberLevel(
      json.id,
      json.name,
      json.MaxBorrowableBooks,
      json.DueDateCount,
      json.BorrowReadOnly,
      json.feeForDay
    );
  }
}

export default {
  Writer,
  UserLevel,
  UserUpdate,
  Publisher,
  Member,
  Importer,
  Book,
  AccountUpdate,
  LoginRequest,
  MemberLevel
};
