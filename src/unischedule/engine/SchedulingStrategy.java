package unischedule.engine;
import unischedule.model.Model.*;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
public interface SchedulingStrategy {
    Schedule generate(Project project, BooleanSupplier cancelled, Consumer<String> progress);
    String name();
}
