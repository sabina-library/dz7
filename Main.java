import java.util.*;

public class Main {

    public static void main(String[] args) {

        System.out.println("=== COMMAND PATTERN ===");

        Light light = new Light();
        Door door = new Door();
        Thermostat thermostat = new Thermostat();
        TV tv = new TV();

        Invoker invoker = new Invoker();

        invoker.executeCommand(new LightOn(light));
        invoker.executeCommand(new DoorOpen(door));
        invoker.executeCommand(new TempUp(thermostat));
        invoker.executeCommand(new TVOn(tv));

        invoker.undo();
        invoker.undo();
        invoker.undo();
        invoker.undo();
        invoker.undo();

        System.out.println("\n=== TEMPLATE METHOD PATTERN ===");

        Beverage tea = new Tea();
        tea.prepare();

        Beverage coffee = new Coffee();
        coffee.prepare();

        Beverage chocolate = new HotChocolate();
        chocolate.prepare();

        System.out.println("\n=== MEDIATOR PATTERN ===");

        ChatRoom chat = new ChatRoom();

        ChatUser u1 = new ChatUser("Alice");
        ChatUser u2 = new ChatUser("Bob");
        ChatUser u3 = new ChatUser("Charlie");

        chat.add(u1);
        chat.add(u2);
        chat.add(u3);

        u1.send("Hello everyone!");
        u2.privateSend("Hi Alice!", u1);

        chat.remove(u3);
        u3.send("Am I still here?");
    }
}

interface Command {
    void execute();
    void undo();
}

class Light {
    void on() { System.out.println("Light ON"); }
    void off() { System.out.println("Light OFF"); }
}

class Door {
    void open() { System.out.println("Door OPEN"); }
    void close() { System.out.println("Door CLOSED"); }
}

class Thermostat {
    int temp = 20;
    void up() { temp++; System.out.println("Temp: " + temp); }
    void down() { temp--; System.out.println("Temp: " + temp); }
}

class TV {
    void on() { System.out.println("TV ON"); }
    void off() { System.out.println("TV OFF"); }
}

class LightOn implements Command {
    Light light;
    LightOn(Light l) { light = l; }
    public void execute() { light.on(); }
    public void undo() { light.off(); }
}

class DoorOpen implements Command {
    Door door;
    DoorOpen(Door d) { door = d; }
    public void execute() { door.open(); }
    public void undo() { door.close(); }
}

class TempUp implements Command {
    Thermostat t;
    TempUp(Thermostat t) { this.t = t; }
    public void execute() { t.up(); }
    public void undo() { t.down(); }
}

class TVOn implements Command {
    TV tv;
    TVOn(TV t) { tv = t; }
    public void execute() { tv.on(); }
    public void undo() { tv.off(); }
}

class Invoker {
    Stack<Command> history = new Stack<>();
    void executeCommand(Command c) {
        c.execute();
        history.push(c);
    }
    void undo() {
        if (!history.isEmpty())
            history.pop().undo();
        else
            System.out.println("Nothing to undo");
    }
}

abstract class Beverage {
    final void prepare() {
        boil();
        brew();
        pour();
        if (wantCondiments())
            add();
    }

    void boil() { System.out.println("Boiling water"); }
    void pour() { System.out.println("Pouring into cup"); }

    abstract void brew();
    abstract void add();

    boolean wantCondiments() { return true; }
}

class Tea extends Beverage {
    void brew() { System.out.println("Steeping tea"); }
    void add() { System.out.println("Adding lemon"); }
}

class Coffee extends Beverage {
    void brew() { System.out.println("Brewing coffee"); }
    void add() { System.out.println("Adding sugar and milk"); }

    boolean wantCondiments() {
        Scanner sc = new Scanner(System.in);
        System.out.print("Add sugar and milk? (yes/no): ");
        String ans = sc.nextLine();
        return ans.equalsIgnoreCase("yes");
    }
}

class HotChocolate extends Beverage {
    void brew() { System.out.println("Mixing chocolate"); }
    void add() { System.out.println("Adding marshmallows"); }
}

interface Mediator {
    void send(String msg, ChatUser sender);
    void privateSend(String msg, ChatUser sender, ChatUser receiver);
    void add(ChatUser user);
    void remove(ChatUser user);
}

class ChatRoom implements Mediator {
    List<ChatUser> users = new ArrayList<>();

    public void add(ChatUser u) {
        users.add(u);
        u.setMediator(this);
        System.out.println(u.name + " joined chat");
    }

    public void remove(ChatUser u) {
        users.remove(u);
        System.out.println(u.name + " left chat");
    }

    public void send(String msg, ChatUser sender) {
        if (!users.contains(sender)) {
            System.out.println("User not in chat");
            return;
        }
        for (ChatUser u : users)
            if (u != sender)
                u.receive(msg, sender.name);
    }

    public void privateSend(String msg, ChatUser sender, ChatUser receiver) {
        if (users.contains(sender) && users.contains(receiver))
            receiver.receive("(Private) " + msg, sender.name);
    }
}

class ChatUser {
    String name;
    Mediator mediator;

    ChatUser(String name) { this.name = name; }

    void setMediator(Mediator m) { mediator = m; }

    void send(String msg) {
        if (mediator != null)
            mediator.send(msg, this);
        else
            System.out.println("Not connected");
    }

    void privateSend(String msg, ChatUser r) {
        if (mediator != null)
            mediator.privateSend(msg, this, r);
    }

    void receive(String msg, String sender) {
        System.out.println(sender + " to " + name + ": " + msg);
    }
}