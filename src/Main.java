import java.util.ArrayList;
import java.util.List;

/* =========================
   1) Common component
   ========================= */
abstract class OrgComponent {
    protected String name;

    public OrgComponent(String name) { this.name = name; }

    // composite-friendly operations (leaf will throw unless overridden)
    public void add(OrgComponent c) { throw new UnsupportedOperationException("Cannot add to this component"); }
    public void remove(OrgComponent c) { throw new UnsupportedOperationException("Cannot remove from this component"); }

    // required operations
    public abstract double getTotalSalary();         // sum for this node (employee = own salary)
    public abstract String toXml(int indent);        // XML with indentation helper

    // convenience facades (single-call requirements)
    public final void printTotalSalary() {
        System.out.printf("Total salary = %.2f%n", getTotalSalary());
    }
    public final void printXml() {
        System.out.println(toXml(0));
    }

    // tiny helper for pretty XML
    protected static String ind(int n) { return "  ".repeat(n); }
}

/* =========================
   2) Leaf: Employee
   ========================= */
class Employee extends OrgComponent {
    private double salary;

    public Employee(String name, double salary) {
        super(name);
        this.salary = salary;
    }

    @Override
    public double getTotalSalary() { return salary; }

    @Override
    public String toXml(int indent) {
        return ind(indent) + "<employee name=\"" + escape(name) + "\" salary=\"" + salary + "\"/>";
    }

    private static String escape(String s) {
        return s.replace("&","&amp;").replace("<","&lt;").replace(">","&gt;").replace("\"","&quot;");
    }
}

/* =========================
   3) Composite: Department
   ========================= */
class Department extends OrgComponent {
    private final List<OrgComponent> children = new ArrayList<>();

    public Department(String name) {
        super(name);
    }

    @Override
    public void add(OrgComponent c) { children.add(c); }

    @Override
    public void remove(OrgComponent c) { children.remove(c); }

    @Override
    public double getTotalSalary() {
        double sum = 0.0;
        for (OrgComponent c : children) sum += c.getTotalSalary();
        return sum;
    }

    @Override
    public String toXml(int indent) {
        StringBuilder sb = new StringBuilder();
        sb.append(ind(indent)).append("<department name=\"").append(escape(name)).append("\">\n");
        for (OrgComponent c : children) sb.append(c.toXml(indent + 1)).append("\n");
        sb.append(ind(indent)).append("</department>");
        return sb.toString();
    }

    private static String escape(String s) {
        return s.replace("&","&amp;").replace("<","&lt;").replace(">","&gt;").replace("\"","&quot;");
    }
}

/* =========================
   4) Demo / Client
   ========================= */
public class Main {

    public static void main(String[] args) {
        // Build organization tree (add in single method calls)
        Department root = new Department("Metropolia Inc.");

        Department engineering = new Department("Engineering");
        Department backend = new Department("Backend Team");
        Department frontend = new Department("Frontend Team");

        engineering.add(backend);
        engineering.add(frontend);

        backend.add(new Employee("Artem", 4100));
        backend.add(new Employee("Michael", 4300));

        frontend.add(new Employee("Matias", 3900));
        frontend.add(new Employee("Farha", 4200));

        Department hr = new Department("HR");
        hr.add(new Employee("Aisha", 3200));

        root.add(engineering);
        root.add(hr);

        // Single call → total salary
        root.printTotalSalary(); // -> Total salary = XXXX.xx

        // Single call → whole structure as XML
        root.printXml();

        // Show remove works (single call)
        // e.g., remove one employee and print again
        frontend.remove(new Employee("dummy", 0)); // no-op since different instance
        // Normally you’d keep references to remove exact objects; here’s one demo:
        // remove the whole HR department at once:
        root.remove(hr);

        System.out.println("\nAfter removing HR:");
        root.printTotalSalary();
        root.printXml();
    }
}
