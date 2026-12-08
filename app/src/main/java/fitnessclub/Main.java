package fitnessclub;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.sql.Timestamp;
import java.util.Scanner;



public class Main {


    public static void main(String[] args){
        System.out.println("welcome to the fitness club management system");
        fitnessclub club = new fitnessclub();
        TrainerFunctions trainer = new TrainerFunctions();
        AdminFunctions admin = new AdminFunctions();

        //club.testFunc();
        //club.getAllMembers();
        //club.registerTrainer("john", "doe", "john.doe2@example.com", "123-456-7890");
        //club.registerAdmin("jane", "smith", "jane.smith2@example.com", "098-765-4321");
        //club.healthEntry(java.sql.Timestamp.valueOf("2023-01-01 00:00:00"), 1, 180.0, 75.0, 20.0, 70);
        //club.health_history(1);
        //club.add_fitness_goal(9000,9001, "lose weight", java.sql.Date.valueOf("2024-01-01"), java.sql.Date.valueOf("2027-01-01"), "in progress", 10);
        //club.editMember(9001, "iassen", "pelev", "test.member@example.com",null , null, "male");

        //club.dasboard(8001);
        //club.group_class_registration(8002, 8002);
        //club.pt_session_registration(1,2,1, java.sql.Date.valueOf("2026-11-24"),java.sql.Timestamp.valueOf("2026-11-24 10:00:00"),java.sql.Timestamp.valueOf("2026-11-24 11:00:00"),9001);
        Scanner sc = new Scanner(System.in);
        String role = null;
        String choice = null;
        ByteArrayOutputStream buf;
        String first;
        String second;
        int id=0;
        PrintStream original;
   



        while (true) {
            if (role == null) {
                System.out.print("Login as (admin/member/trainer/exit): ");
                String r = sc.nextLine().trim().toLowerCase();
                if (r.equals("exit")) break;
                if (!r.equals("admin") && !r.equals("member") && !r.equals("trainer")) {
                    System.out.println("Invalid role.");
                    continue;
                }
                System.out.print("Enter your ID: ");
                try {
                    id = Integer.parseInt(sc.nextLine().trim());
                    boolean valid = r.equals("admin")
                            ? club.idExists("admin_staff", "admin_id", id)
                            : r.equals("trainer")
                            ? club.idExists("trainer", "trainer_id", id)
                            : club.idExists("member", "member_id", id);
                    if (valid) role = r;
                    else System.out.println("ID not found.");
                } catch (NumberFormatException e) {
                    System.out.println("ID must be a number.");
                }
                continue;
            }

            if (role.equals("trainer")) {
                trainer.menu(sc, id);
                role = null;
                continue;
            }

            System.out.println("\n--- " + role + " menu ---");
            if (role.equals("admin")) {
                System.out.println("1. View all members");
                System.out.println("2. Test getAllMembers");
                System.out.println("3. Register trainer");
                System.out.println("4. Test registerTrainer");
                System.out.println("5. Register admin");
                System.out.println("6. Test registerAdmin");
                System.out.println("7. Register member");
                System.out.println("8. Test registerMember");
                System.out.println("9. Rooms, maintenance, classes and billing");

            
            System.out.println("0. Logout");
            System.out.print("Choose: ");
            choice = sc.nextLine().trim();

            if (choice.equals("0")) {
                role = null;
                continue;
            } else if (choice.equals("1") && role.equals("admin")) {
                club.getAllMembers();
            } else if (choice.equals("2") && role.equals("admin")) {
                original = System.out;
                buf = new ByteArrayOutputStream();
                System.setOut(new PrintStream(buf));
                club.getAllMembers();
                System.setOut(original);
                System.out.println(buf.toString().contains("Member ID: 1")
                        ? "[PASS] getAllMembers success"
                        : "[FAIL] getAllMembers success");

            } else if (choice.equals("3") && role.equals("admin")) {
                club.registerTrainer("Example", "Trainer", "example.trainer@fitclub.ca", "613-555-0298");
            
            } else if (choice.equals("4") && role.equals("admin")) {
                original = System.out;
               buf = new ByteArrayOutputStream();
                System.setOut(new PrintStream(buf));
                club.registerTrainer("Test", "Trainer", "test.trainer@fitclub.ca", "613-555-0299");
                first = buf.toString();
                buf.reset();
                club.registerTrainer("Test", "Trainer", "test.trainer@fitclub.ca", "613-555-0299");
                second = buf.toString();
                System.setOut(original);

                System.out.println(first.contains("registered successfully")
                        ? "[PASS] registerTrainer success" : "[FAIL] registerTrainer success");
                System.out.println(!second.contains("registered successfully")
                        ? "[PASS] registerTrainer failure (duplicate email)" : "[FAIL] registerTrainer failure (duplicate email)");

                } else if (choice.equals("5") && role.equals("admin")) {
                    club.registerAdmin("Example", "Admin", "example.admin@fitclub.ca", "613-555-0098");
                } else if (choice.equals("6") && role.equals("admin")) {
                    original = System.out;
                    buf = new ByteArrayOutputStream();
                    System.setOut(new PrintStream(buf));
                    club.registerAdmin("Test", "Admin", "test.admin@fitclub.ca", "613-555-0099");
                    first = buf.toString();
                    buf.reset();
                    club.registerAdmin("Test", "Admin", "test.admin@fitclub.ca", "613-555-0099");
                    second = buf.toString();
                    System.setOut(original);

                    System.out.println(first.contains("registered successfully")
                            ? "[PASS] registerAdmin success" : "[FAIL] registerAdmin success");
                    System.out.println(!second.contains("registered successfully")
                            ? "[PASS] registerAdmin failure (duplicate email)" : "[FAIL] registerAdmin failure (duplicate email)");

                    } else if (choice.equals("7") && role.equals("admin")) {
                    club.registerMember("Example", "Member", "example.member@email.com", "613-555-0097", "1999-01-01", "Other");
                    } else if (choice.equals("8") && role.equals("admin")) {
                        original = System.out;
                        buf = new ByteArrayOutputStream();
                        System.setOut(new PrintStream(buf));
                        club.registerMember("Test", "Member", "test.member@email.com", "613-555-0096", "1999-01-01", "Other");
                        first = buf.toString();
                        buf.reset();
                        club.registerMember("Test", "Member", "test.member@email.com", "613-555-0096", "1999-01-01", "Other");
                        second = buf.toString();
                        System.setOut(original);

                        System.out.println(first.contains("registered successfully")
                                ? "[PASS] registerMember success" : "[FAIL] registerMember success");
                        System.out.println(!second.contains("registered successfully")
                                ? "[PASS] registerMember failure (duplicate email)" : "[FAIL] registerMember failure (duplicate email)");
                    } else if (choice.equals("9") && role.equals("admin")) {
                        admin.menu(sc, id);
                    }
                }

                    else if (role.equals("member")) {
                        System.out.println("Some views only applicable to your member id. To test another member, log in with their id first! "+
                        "Tests will be applied to the member id with which you are logged in to.");
                        System.out.println("1. Edit member");
                        System.out.println("2. Test editMember");
                        System.out.println("3. Add health entry");
                        System.out.println("4. Test healthEntry");
                        System.out.println("5. View my health history");
                        System.out.println("6. Test health_history");
                        System.out.println("7. Add fitness goal");
                        System.out.println("8. Test add_fitness_goal");
                        System.out.println("9. View dashboard");
                        System.out.println("10. Test dasboard");
                        System.out.println("11. Register for group class");
                        System.out.println("12. Test group_class_registration");
                        System.out.println("13. Book PT session");
                        System.out.println("14. Test pt_session_registration");
                        System.out.println("0. Logout");
                        System.out.print("Choose: ");
                        choice = sc.nextLine().trim();


                    
                    
                        if (choice.equals("0")) {
                        role = null;
                        continue;




                    } else if (choice.equals("1") && role.equals("member")) {
                        club.editMember(5, "Edited", "Member", "edited.member@email.com", "613-555-0095", java.sql.Date.valueOf("1999-01-01"), "Other");
                    } else if (choice.equals("2") && role.equals("member")) {
                        original = System.out;
                        buf = new ByteArrayOutputStream();
                        System.setOut(new PrintStream(buf));
                        club.editMember(id, "Edited", "Member", "edited.member@email.com", "613-555-0095", java.sql.Date.valueOf("1999-01-01"), "Other");
                        first = buf.toString();
                        buf.reset();
                        club.editMember(9999, "Edited", "Member", "edited.member@email.com", "613-555-0095", java.sql.Date.valueOf("1999-01-01"), "Other");
                        second = buf.toString();
                        System.setOut(original);

                        System.out.println(first.contains("successfully")
                            ? "[PASS] editMember success" : "[FAIL] editMember success");
                        System.out.println(second.contains("not found")
                            ? "[PASS] editMember failure (member not found)" : "[FAIL] editMember failure (member not found)");
                        
                    } else if (choice.equals("3") && role.equals("member")) {
                        club.healthEntry(new java.sql.Timestamp(System.currentTimeMillis()), id, 165, 61.0, 23.0, 98);
                    } else if (choice.equals("4") && role.equals("member")) {
                        original = System.out;
                        buf = new ByteArrayOutputStream();
                        System.setOut(new PrintStream(buf));
                        club.healthEntry(new java.sql.Timestamp(System.currentTimeMillis()), id, 180, 82.0, 19.0, 99);
                        first = buf.toString();
                        buf.reset();
                        club.healthEntry(new java.sql.Timestamp(System.currentTimeMillis()), 9999, 180, 82.0, 19.0, 99);
                        second = buf.toString();
                        System.setOut(original);

                        System.out.println(first.contains("added successfully")
                        ? "[PASS] healthEntry success" : "[FAIL] healthEntry success");
                        System.out.println(!second.contains("added successfully")
                        ? "[PASS] healthEntry failure (member not found)" : "[FAIL] healthEntry failure (member not found)");


                    } else if (choice.equals("5") && role.equals("member")) {
                        club.health_history(id);
                    } else if (choice.equals("6") && role.equals("member")) {
                        original = System.out;
                        buf = new ByteArrayOutputStream();
                        System.setOut(new PrintStream(buf));
                        club.health_history(1);
                        first = buf.toString();
                        buf.reset();
                        club.health_history(9999);
                        second = buf.toString();
                        System.setOut(original);

                        System.out.println(first.contains("Entry Time:")
                                ? "[PASS] health_history success" : "[FAIL] health_history success");
                        System.out.println(!second.contains("Entry Time:")
                                ? "[PASS] health_history failure (member has no entries)" : "[FAIL] health_history failure (member has no entries)");

                    } else if (choice.equals("7") && role.equals("member")) {
                        club.add_fitness_goal(100, id, "Target Weight (kg)", java.sql.Date.valueOf("2026-01-01"), java.sql.Date.valueOf("2026-12-31"), "active", 70f);
                    } else if (choice.equals("8") && role.equals("member")) {
                        original = System.out;
                        buf = new ByteArrayOutputStream();
                        System.setOut(new PrintStream(buf));
                        club.add_fitness_goal(101, 5, "Target Weight (kg)", java.sql.Date.valueOf("2026-01-01"), java.sql.Date.valueOf("2026-12-31"), "active", 70f);
                        first = buf.toString();
                        buf.reset();
                        club.add_fitness_goal(102, 9999, "Target Weight (kg)", java.sql.Date.valueOf("2026-01-01"), java.sql.Date.valueOf("2026-12-31"), "active", 70f);
                        second = buf.toString();
                        System.setOut(original);

                        System.out.println(first.contains("added successfully")
                            ? "[PASS] add_fitness_goal success" : "[FAIL] add_fitness_goal success");
                        System.out.println(second.contains("not found")
                            ? "[PASS] add_fitness_goal failure (member not found)" : "[FAIL] add_fitness_goal failure (member not found)");

                    }else if (choice.equals("9") && role.equals("member")) {
                        club.dasboard(id);
                    } else if (choice.equals("10") && role.equals("member")) {
                        original = System.out;
                        buf = new ByteArrayOutputStream();
                        System.setOut(new PrintStream(buf));
                        club.dasboard(1);
                        first = buf.toString();
                        buf.reset();
                        club.dasboard(9999);
                        second = buf.toString();
                        System.setOut(original);

                        System.out.println(first.contains("Goal type:")
                            ? "[PASS] dasboard success" : "[FAIL] dasboard success");
                        System.out.println(second.contains("not found")
                            ? "[PASS] dasboard failure (member not found)" : "[FAIL] dasboard failure (member not found)");


                    } else if (choice.equals("11") && role.equals("member")) {
                        club.group_class_registration(id, 1);
                    } else if (choice.equals("12") && role.equals("member")) {
                        original = System.out;
                        buf = new ByteArrayOutputStream();
                        System.setOut(new PrintStream(buf));
                        club.group_class_registration(4, 1);
                        first = buf.toString();
                        buf.reset();
                        club.group_class_registration(2, 4);
                        second = buf.toString();
                        buf.reset();
                        club.group_class_registration(1, 1);
                        String third = buf.toString();
                        buf.reset();
                        club.group_class_registration(1, 9999);
                        String fourth = buf.toString();
                        System.setOut(original);

                        System.out.println(first.contains("inserted into class")
                                ? "[PASS] group_class_registration success" : "[FAIL] group_class_registration success");
                        System.out.println(second.contains("MAX CAPACITY REACHED")
                                ? "[PASS] group_class_registration failure (class full)" : "[FAIL] group_class_registration failure (class full)");
                        System.out.println(!third.contains("inserted into class")
                                ? "[PASS] group_class_registration failure (already registered)" : "[FAIL] group_class_registration failure (already registered)");
                        System.out.println(!fourth.contains("inserted into class")
                                ? "[PASS] group_class_registration failure (class not found)" : "[FAIL] group_class_registration failure (class not found)");  
                                
                                
                    } else if (choice.equals("13") && role.equals("member")) {
                        club.pt_session_registration(id, 1, 3, java.sql.Date.valueOf("2030-01-01"),
                                Timestamp.valueOf("2030-01-01 11:00:00"), Timestamp.valueOf("2030-01-01 12:00:00"), 103);
                    } else if (choice.equals("14") && role.equals("member")) {
                        original = System.out;
                        buf = new ByteArrayOutputStream();
                        System.setOut(new PrintStream(buf));
                        club.pt_session_registration(1, 1, 3, java.sql.Date.valueOf("2030-01-01"),
                                Timestamp.valueOf("2030-01-01 09:00:00"), Timestamp.valueOf("2030-01-01 10:00:00"), 100);
                        first = buf.toString();
                        buf.reset();
                        club.pt_session_registration(1, 1, 3, java.sql.Date.valueOf("2030-01-01"),
                                Timestamp.valueOf("2030-01-01 11:00:00"), Timestamp.valueOf("2030-01-01 10:00:00"), 101);
                        second = buf.toString();
                        buf.reset();
                        club.pt_session_registration(1, 1, 3, java.sql.Date.valueOf("2030-01-01"),
                                Timestamp.valueOf("2030-01-01 13:00:00"), Timestamp.valueOf("2030-01-01 14:00:00"), 102);
                        String third = buf.toString();
                        buf.reset();
                        club.pt_session_registration(2, 1, 3, java.sql.Date.valueOf("2030-01-01"),
                                Timestamp.valueOf("2030-01-01 09:00:00"), Timestamp.valueOf("2030-01-01 10:00:00"), 101);
                        String fourth = buf.toString();
                        System.setOut(original);

                        System.out.println(first.contains("created on")
                                ? "[PASS] pt_session_registration success" : "[FAIL] pt_session_registration success");
                        System.out.println(second.contains("start time cannot be after end time")
                                ? "[PASS] pt_session_registration failure (start after end)" : "[FAIL] pt_session_registration failure (start after end)");
                        System.out.println(!third.contains("created on")
                                ? "[PASS] pt_session_registration failure (outside availability)" : "[FAIL] pt_session_registration failure (outside availability)");
                        System.out.println(fourth.contains("conflicting session")
                                ? "[PASS] pt_session_registration failure (room already booked)" : "[FAIL] pt_session_registration failure (room already booked)");
                    
                    }
                    } else {
                        role=null;
                        System.out.println("Invalid option.");
                        continue;
                    }
                
            
                    
        }
        sc.close();





    }
}