import java.util.Scanner;

class Student {
    private String name;
    private int bagSize;

    public Student(String name, int bagSize) {  // null guards against missing object references
        if (name == null || name.isBlank()) { //no real characters — either empty "" or only spaces/tabs/newlines
            throw new IllegalArgumentException("Error: student name must not be empty");
        }
        validateBagSize(bagSize);//1 100
        this.name = name.trim(); //removes spaces
        this.bagSize = bagSize;
    }

    private void validateBagSize(int size) {
        if (size < 1 || size > 100) {
            throw new IllegalArgumentException("Error: a bag must have 1-100 l");
        }
    }

    public String getName() {
        return name;
    }
    //peek numbers(getter)
    public int getBagSize() {
        return bagSize;
    }

    public void setBagSize(int bagSize) {//changer button(setter)
        validateBagSize(bagSize);
        this.bagSize = bagSize;
    }
}

class Locker {
    private int number;
    private int size;
    private Student owner;

    public Locker(int number, int size) {
        if (number <= 0) {
            throw new IllegalArgumentException("Error: locker number must be positive");
        }
        if (size < 1 || size > 100) {
            throw new IllegalArgumentException("Error: a locker size must be 1-100 l");
        }
        this.number = number;
        this.size = size;
        this.owner = null;
    }

    public int getNumber() {
        return number;
    }

    public int getSize() {
        return size;
    }

    public Student getOwner() {
        return owner;
    }

    public boolean isFree() {
        return owner == null;
    }

    public void put(Student student) {
        if (student == null) {
            throw new IllegalArgumentException("Error: student is null");
        }
        if (!isFree()) {
            throw new IllegalStateException("Error: locker " + number + " is already occupied");
        }
        if (student.getBagSize() > size) {
            throw new IllegalArgumentException("Error: bag does not fit locker " + number);
        }
        this.owner = student;
    }

    public Student take() {
        if (isFree()) {
            throw new IllegalStateException("Error: locker " + number + " is already free");
        }
        Student taken = this.owner; //save in temprr v
        this.owner = null; //frees up the locker
        return taken;
    }

    public int getEmptySpace() {
        if (isFree()) {//if locker is free,returns the size
            return size;
        }
        return size - owner.getBagSize();//if occupied ,outp the rest
    }

    public String formatStatus() {
        if (isFree()) {
            return "Locker " + number + " (" + size + " l): free";
        }
        return "Locker " + number + " (" + size + " l): " + owner.getName()
                + ", bag " + owner.getBagSize() + " l, empty " + getEmptySpace() + " l";
    }
}

class LockerRoom {
    private Locker[] lockers;
    private int count;//hoe many lck was added

    public LockerRoom(int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("Error: capacity must be positive");
        }
        this.lockers = new Locker[capacity];
        this.count = 0;
    }

    public void addLocker(int size) {
        if (count >= lockers.length) {//checkin if its fillin in(array)
            throw new IllegalStateException("Error: locker room is full");
        }
        Locker locker = new Locker(count + 1, size);
        lockers[count] = locker;
        count++;
    }

    public int findLockerNumber(String studentName) {
        if (studentName == null) {
            return -1;
        }
        for (int i = 0; i < count; i++) {
            Locker l = lockers[i];
            if (!l.isFree() && l.getOwner().getName().equals(studentName)) {//eq compare contents
                return l.getNumber();
            }
        }
        return -1;//if it didnt f
    }

    public String put(Student student) {
        if (student == null) {
            return "Error: invalid student";
        }
        if (findLockerNumber(student.getName()) != -1) {
            return "Error: " + student.getName() + " already has a locker";
        }//the "one locker per student" rule

        Locker best = null;
        for (int i = 0; i < count; i++) {
            Locker current = lockers[i];
            if (current.isFree() && current.getSize() >= student.getBagSize()) {
                if (best == null
                        || current.getSize() < best.getSize()
                        || (current.getSize() == best.getSize() && current.getNumber() < best.getNumber())) {
                    best = current;
                }
            }// goes through lckrs and selects the best 1: an available locker that can fit his bag, with the smallest possible size; in next row he chooses the1 w the l n.
        }

        if (best == null) {
            return "Error: no free locker for " + student.getName();
            // If there isn’t a suitable one

        }

        best.put(student);
        return student.getName() + " -> locker " + best.getNumber() + " (" + best.getSize() + " l)";
    }//Otherwise this g b l

    public String take(String studentName) {
        for (int i = 0; i < count; i++) {
            Locker current = lockers[i];
            if (!current.isFree() && current.getOwner().getName().equals(studentName)) {
                current.take();
                return studentName + " took the bag from locker " + current.getNumber();
            }//finds an occupied student locker, calls current.take(), and returns a message
        }
        return "Error: " + studentName + " has no locker";
    }

    public String where(String studentName) {
        int number = findLockerNumber(studentName);
        if (number == -1) {
            return "Error: " + studentName + " has no locker";
        }//shows the occupied lck or msg
        return studentName + ": locker " + number;
    }

    public String status() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < count; i++) {
            if (i > 0) sb.append("\n");
            sb.append(lockers[i].formatStatus());
        }//brings together frmst n with strbuil seperate them
        return sb.toString();
    }

    public String report() {
        int occupied = 0;
        int freeVolume = 0;
        int occupiedVolume = 0;
        int bagsVolume = 0;
        int emptyInOccupied = 0;

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < count; i++) {
            Locker l = lockers[i];
            if (i > 0) sb.append("\n");
            sb.append(l.formatStatus());//updating the status of lckrs.occup+bags

            if (l.isFree()) {
                freeVolume += l.getSize();//free lck to fv
            } else {//if occupied
                occupied++;
                int bag = l.getOwner().getBagSize();
                int empty = l.getEmptySpace();//gettin the rest space in lck
                bagsVolume += bag;
                emptyInOccupied += empty;
                occupiedVolume += l.getSize();
            }
        }//loop types every lcks

        sb.append("\nOccupied lockers: ").append(occupied).append(" of ").append(count);
        sb.append("\nFree volume: ").append(freeVolume).append(" l");
        sb.append("\nOccupied volume: ").append(occupiedVolume).append(" l")
                .append(" (bags ").append(bagsVolume).append(" l")
                .append(", empty ").append(emptyInOccupied).append(" l)");
        return sb.toString();
    }
}

public class Main {
    private static LockerRoom createDefaultRoom() {
        LockerRoom room = new LockerRoom(6);
        int[] sizes = {10, 20, 20, 30, 50, 80};
        for (int s : sizes) {
            room.addLocker(s);
        }
        return room;
    }

    private static int parseIntSafe(String token) {
        try {
            return Integer.parseInt(token);//parseIntSafe tryin to chng to int
        } catch (NumberFormatException e) {
            return Integer.MIN_VALUE;//if typin not n,cathcin it and type int min v
        }
    }

    public static void main(String[] args) {
        if (args.length > 0 && args[0].equals("--task4")) {
            runTask4("262353");
            return;
        }

        Scanner scanner = new Scanner(System.in);
        LockerRoom room = null;

        while (scanner.hasNextLine()) {
            String line = scanner.nextLine().trim();//removing spaces
            if (line.isEmpty()) continue;

            String[] parts = line.split("\\s+");//spltn by parts
            String cmd = parts[0];//the first word is command(get,try,and etc)

            if (cmd.equals("init")) {
                if (parts.length < 2) {
                    System.out.println("Error: missing locker count");
                    continue;
                }
                int n = parseIntSafe(parts[1]);//safely chng 2nd word to number
                if (n <= 0 || n > 1000) {
                    System.out.println("Error: invalid locker count");
                    continue;
                }
                room = new LockerRoom(n);
                for (int i = 0; i < n; i++) {
                    if (!scanner.hasNext()) {
                        System.out.println("Error: not enough locker sizes");
                        room = null;//readin exact type of numbers like20,30,40
                        break;
                    }
                    String tok = scanner.next();
                    int size = parseIntSafe(tok);
                    //by accident word
                    try {
                        room.addLocker(size);
                    } catch (IllegalArgumentException | IllegalStateException e) {
                        System.out.println(e.getMessage());//if number <1 >100
                        room = null;
                        break;
                    }
                }
                if (scanner.hasNextLine()) {
                    scanner.nextLine();//eats the rest ,to not get error
                }
                if (room != null) {
                    System.out.println(room.status());//if everyth ok, js print
                }
            } else if (cmd.equals("put")) {
                if (room == null) room = createDefaultRoom();
                if (parts.length < 3) {
                    System.out.println("Error: usage put <name> <bagSize>");
                    continue;
                }
                int size = parseIntSafe(parts[2]);//by accident word ,js to number int min v
                try {
                    Student student = new Student(parts[1], size);
                    System.out.println(room.put(student));//creating student,giving locker by rule lckroom
                } catch (IllegalArgumentException e) {
                    System.out.println(e.getMessage());//
                    // if the Student constructor rejected the data after all,type error but no break all program
                }
            } else if (cmd.equals("take")) {//if there is no room,creatin new
                if (room == null) room = createDefaultRoom();
                if (parts.length < 2) {
                    System.out.println("Error: usage take <name>");
                    continue;//clear out the locker and type answer
                }
                System.out.println(room.take(parts[1]));
            } else if (cmd.equals("where")) {
                if (room == null) room = createDefaultRoom();
                if (parts.length < 2) {
                    System.out.println("Error: usage where <name>");//error if it deossnt save anything
                    continue;//checkin of presence of std
                }
                System.out.println(room.where(parts[1]));
            } else if (cmd.equals("status")) {//type all lckrs
                if (room == null) room = createDefaultRoom();
                System.out.println(room.status());
            } else if (cmd.equals("report")) {//type all occupied lckrs n bags
                if (room == null) room = createDefaultRoom();
                System.out.println(room.report());
            } else {//accidently typed smth othrt ,goes error
                System.out.println("Error: unknown command");
            }
        }
    }

    private static void runTask4(String barcode) {
        LockerRoom room = createDefaultRoom();//creat new room
        Student[] students = new Student[6];//aray for 6 students
        for (int i = 0; i < 6; i++) {
            int d = barcode.charAt(i) - '0';//chng it to ascii number
            int bagSize = (d + 1) * 5;//formula from the task
            students[i] = new Student("S" + (i + 1), bagSize);//calculated bag size.
            System.out.println(room.put(students[i]));
        }
        System.out.println(room.take("S2"));
        System.out.println(room.take("S5"));
        System.out.println(room.put(new Student("S7", 40)));
        System.out.println(room.put(new Student("S8", 15)));//on the fly, attempts to assign lockers to them, and prints the result.
        System.out.println(room.report());
    }
}