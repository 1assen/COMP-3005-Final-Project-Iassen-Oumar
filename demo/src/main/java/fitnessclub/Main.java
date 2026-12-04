package fitnessclub;




public class Main {


    public static void main(String[] args){
        System.out.println("welcome to the fitness club management system");
        fitnessclub club = new fitnessclub();

       //club.testFunc();
        //club.getAllMembers();
        //club.registerTrainer("john", "doe", "john.doe2@example.com", "123-456-7890");
        //club.registerAdmin("jane", "smith", "jane.smith2@example.com", "098-765-4321");
        //club.healthEntry(java.sql.Timestamp.valueOf("2023-01-01 00:00:00"), 1, 180.0, 75.0, 20.0, 70);
        //club.health_history(1);
        //club.add_fitness_goal(9000,9001, "lose weight", java.sql.Date.valueOf("2024-01-01"), java.sql.Date.valueOf("2027-01-01"), "in progress", 10);
        //club.editMember(9001, "iassen", "pelev", "test.member@example.com",null , null, "male");

        club.dasboard(8001);
    }
}
