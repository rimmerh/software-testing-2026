package ilp.cw.ilp_cw2;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.util.List;
import java.util.function.DoublePredicate;
import java.util.function.Predicate;

public class Query {
    @NotNull
    private String attribute;
    @NotNull
    @Pattern(regexp = "^(=|<|>|<=|>=)$", message = "Operator must be one of: =, <, >, <=, >=")
    private String operator;
    @NotNull
    private String value;
    private static final List<String> VALID_ATTRIBUTES = List.of(
            "id",
            "capacity",
            "cooling",
            "heating",
            "maxCost",
            "maxMoves",
            "costPerMove",
            "costInitial",
            "costFinal");

    public Query(String attribute, String operator, String value) {
        this.attribute = attribute;
        this.operator = operator;
        this.value = value;
    }
    public Predicate<Drone> getPredicate()
    {
        // Converts queries into corresponding predicates
        // These can be used as-are in .stream().filter() statements which is super useful
        // They can also be chained together using .reduce() which is useful for stacking multiple queries
        if (!VALID_ATTRIBUTES.contains(attribute)) {
            throw new IllegalArgumentException("Invalid attribute: '" + attribute + "'. Allowed attributes are: " + VALID_ATTRIBUTES);
        }
        return switch (attribute) {
            case "name" -> (d -> evaluateOperatorString(d.getName(), operator, value));
            case "id" -> (d -> evaluateOperatorInt(Integer.parseInt(d.getId()), operator, Integer.parseInt(value)));
            case "cooling" -> (d -> d.getCooling().toString().equals(value));
            case "heating" -> (d -> d.getHeating().toString().equals(value));
            case "capacity" -> (d -> evaluateOperatorDouble(d.getCapacity(), operator, Double.parseDouble(value)));
            case "maxMoves" -> (d -> evaluateOperatorInt(d.getMaxMoves(), operator, Integer.parseInt(value)));
            case "costPerMove" -> (d -> evaluateOperatorDouble(d.getCostPerMove(), operator, Double.parseDouble(value)));
            case "costInitial" -> (d -> evaluateOperatorDouble(d.getCostInitial(), operator, Double.parseDouble(value)));
            case "costFinal" -> (d -> evaluateOperatorDouble(d.getCostFinal(), operator, Double.parseDouble(value)));
            default ->
                    (d -> false);
        };
    }
    // Comparisons are different depending on predicate type, so different methods are needed to handle each one
    private Boolean evaluateOperatorString(String a, String o, String v)
    {
        if (o.equals("="))
        {
            return a.equals(v);
        }
        else
        {
            return false;
        }
    }
    // This includes ">=" which is out of spec, but useful for evaluating capacity
    // i.e. If a drone's listed capacity is greater than or equal to the required capacity for a delivery, then it can make it
    private Boolean evaluateOperatorDouble(Double a, String o, Double v)
    {
        return switch (o) {
            case "<" -> a < v;
            case ">" -> a > v;
            case ">=" -> a >= v;
            case "!=" -> !a.equals(v);
            default -> a.equals(v);
        };
    }
    private Boolean evaluateOperatorInt(int a, String o, int v)
    {
        if (o.equals("<")) { return a < v;}
        else if (o.equals(">")) { return a > v;}
        else { return a == v;}
    }

    public String getAttribute() {
        return attribute;
    }

    public String getValue() {
        return value;
    }}