package com.example.mcpserver.service;

import com.example.mcpserver.model.MobilePlan;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Plan Service providing MCP tools for querying mobile plans.
 */
@Service
public class PlanService {

    private final List<MobilePlan> plans;

    public PlanService() {
        // Initialize with sample mobile plans
        this.plans = initializePlans();
    }

    /**
     * Get all available mobile plans.
     */
    @Tool(name = "shop_get_all_plans",
            description = "Get all available mobile plans. Returns a list of all plans with their data allowances, prices, and features.")
    public List<MobilePlan> getAllPlans() {
        return plans;
    }

    /**
     * Get plans filtered by category.
     */
    @Tool(name = "shop_get_plans_by_category",
            description = "Get mobile plans filtered by category (e.g., SIM Only, Combo, XO). Returns matching plans with full details.")
    public List<MobilePlan> getPlansByCategory(
            @ToolParam(description = "The plan category to filter by (e.g., SIM Only, Combo, XO, Youth)") String category) {
        return plans.stream()
                .filter(plan -> plan.category().equalsIgnoreCase(category))
                .collect(Collectors.toList());
    }

    /**
     * Get a specific plan by its ID.
     */
    @Tool(name = "shop_get_plan_by_id",
            description = "Get detailed information about a specific mobile plan by its ID.")
    public MobilePlan getPlanById(
            @ToolParam(description = "The unique plan ID (e.g., xo-plus-188, combo-plus-98)") String planId) {
        return plans.stream()
                .filter(plan -> plan.id().equalsIgnoreCase(planId))
                .findFirst()
                .orElse(null);
    }

    /**
     * Search plans by price range.
     */
    @Tool(name = "shop_search_plans_by_price",
            description = "Search for mobile plans within a specific monthly price range. Returns plans sorted by price.")
    public List<MobilePlan> searchPlansByPrice(
            @ToolParam(description = "Minimum monthly price in SGD") double minPrice,
            @ToolParam(description = "Maximum monthly price in SGD") double maxPrice) {
        return plans.stream()
                .filter(plan -> plan.monthlyPrice() >= minPrice && plan.monthlyPrice() <= maxPrice)
                .sorted((a, b) -> Double.compare(a.monthlyPrice(), b.monthlyPrice()))
                .collect(Collectors.toList());
    }

    /**
     * Get 5G enabled plans only.
     */
    @Tool(name = "shop_get_5g_plans",
            description = "Get all mobile plans that include 5G network access.")
    public List<MobilePlan> get5GPlans() {
        return plans.stream()
                .filter(MobilePlan::is5GEnabled)
                .collect(Collectors.toList());
    }

    /**
     * Search plans by minimum data allowance.
     */
    @Tool(name = "shop_search_plans_by_data",
            description = "Search for mobile plans with at least the specified data allowance in GB.")
    public List<MobilePlan> searchPlansByData(
            @ToolParam(description = "Minimum data allowance in GB (e.g., 50, 100, unlimited for unlimited plans)") String minDataGB) {
        if (minDataGB.equalsIgnoreCase("unlimited")) {
            return plans.stream()
                    .filter(plan -> plan.dataAllowance().toLowerCase().contains("unlimited"))
                    .collect(Collectors.toList());
        }

        int minData = Integer.parseInt(minDataGB);
        return plans.stream()
                .filter(plan -> {
                    String data = plan.dataAllowance().toLowerCase();
                    if (data.contains("unlimited")) {
                        return true;
                    }
                    try {
                        int planData = Integer.parseInt(data.replaceAll("[^0-9]", ""));
                        return planData >= minData;
                    } catch (NumberFormatException e) {
                        return false;
                    }
                })
                .collect(Collectors.toList());
    }

    /**
     * Recommend a plan based on usage requirements.
     */
    @Tool(name = "shop_recommend_plan",
            description = "Get a personalized plan recommendation based on user's data needs, budget, and whether they need 5G.")
    public List<MobilePlan> recommendPlan(
            @ToolParam(description = "Monthly data usage in GB (e.g., 20, 50, 100)") int dataUsageGB,
            @ToolParam(description = "Maximum monthly budget in SGD") double maxBudget,
            @ToolParam(description = "Whether 5G access is required") boolean needs5G) {

        return plans.stream()
                .filter(plan -> {
                    // Check 5G requirement
                    if (needs5G && !plan.is5GEnabled()) {
                        return false;
                    }

                    // Check budget
                    if (plan.monthlyPrice() > maxBudget) {
                        return false;
                    }

                    // Check data allowance
                    String data = plan.dataAllowance().toLowerCase();
                    if (data.contains("unlimited")) {
                        return true;
                    }
                    try {
                        int planData = Integer.parseInt(data.replaceAll("[^0-9]", ""));
                        return planData >= dataUsageGB;
                    } catch (NumberFormatException e) {
                        return false;
                    }
                })
                .sorted((a, b) -> Double.compare(a.monthlyPrice(), b.monthlyPrice()))
                .limit(3) // Return top 3 recommendations
                .collect(Collectors.toList());
    }

    private List<MobilePlan> initializePlans() {
        List<MobilePlan> planList = new ArrayList<>();

        // SIM Only Plans
        planList.add(new MobilePlan(
                "sim-only-25",
                "SIM Only 25GB",
                "SIM Only",
                25.00,
                "25GB",
                "Unlimited",
                "Unlimited",
                List.of("No contract", "5G ready", "Free incoming calls", "Data rollover"),
                0,
                true
        ));

        planList.add(new MobilePlan(
                "sim-only-50",
                "SIM Only 50GB",
                "SIM Only",
                35.00,
                "50GB",
                "Unlimited",
                "Unlimited",
                List.of("No contract", "5G ready", "Free incoming calls", "Data rollover", "Caller ID"),
                0,
                true
        ));

        planList.add(new MobilePlan(
                "sim-only-unlimited",
                "SIM Only Unlimited",
                "SIM Only",
                55.00,
                "Unlimited",
                "Unlimited",
                "Unlimited",
                List.of("No contract", "5G ready", "Free incoming calls", "Unlimited data", "Premium 5G speeds"),
                0,
                true
        ));

        // Combo Plans (with device subsidy)
        planList.add(new MobilePlan(
                "combo-plus-68",
                "Combo Plus 68",
                "Combo",
                68.00,
                "30GB",
                "200 mins",
                "500 SMS",
                List.of("Device subsidy eligible", "5G ready", "IDD minutes included", "Free caller ID"),
                24,
                true
        ));

        planList.add(new MobilePlan(
                "combo-plus-98",
                "Combo Plus 98",
                "Combo",
                98.00,
                "60GB",
                "500 mins",
                "Unlimited",
                List.of("Higher device subsidy", "5G ready", "IDD minutes included", "Roaming data", "Free caller ID"),
                24,
                true
        ));

        planList.add(new MobilePlan(
                "combo-plus-128",
                "Combo Plus 128",
                "Combo",
                128.00,
                "100GB",
                "Unlimited",
                "Unlimited",
                List.of("Maximum device subsidy", "5G ready", "IDD minutes included", "Roaming data", "Priority support"),
                24,
                true
        ));

        // XO Premium Plans
        planList.add(new MobilePlan(
                "xo-plus-148",
                "XO Plus 148",
                "XO",
                148.00,
                "120GB",
                "Unlimited",
                "Unlimited",
                List.of("5G Ultra", "Premium device subsidy", "Unlimited roaming (10 countries)", "Concierge service"),
                24,
                true
        ));

        planList.add(new MobilePlan(
                "xo-plus-188",
                "XO Plus 188",
                "XO",
                188.00,
                "Unlimited",
                "Unlimited",
                "Unlimited",
                List.of("5G Ultra", "Maximum device subsidy", "Unlimited roaming (20 countries)", "VIP concierge", "Device protection"),
                24,
                true
        ));

        planList.add(new MobilePlan(
                "xo-plus-258",
                "XO Plus 258",
                "XO",
                258.00,
                "Unlimited",
                "Unlimited",
                "Unlimited",
                List.of("5G Ultra Max", "Ultimate device subsidy", "Unlimited global roaming", "VIP concierge 24/7", "Device protection+", "Airport lounge access"),
                24,
                true
        ));

        // Youth Plans
        planList.add(new MobilePlan(
                "gomo-20",
                "GOMO 20GB",
                "Youth",
                20.00,
                "20GB",
                "Unlimited",
                "Unlimited",
                List.of("No contract", "Digital only", "Free data rollover", "5G access"),
                0,
                true
        ));

        planList.add(new MobilePlan(
                "gomo-50",
                "GOMO 50GB",
                "Youth",
                30.00,
                "50GB",
                "Unlimited",
                "Unlimited",
                List.of("No contract", "Digital only", "Free data rollover", "5G access", "Bonus weekend data"),
                0,
                true
        ));

        planList.add(new MobilePlan(
                "youth-combo-48",
                "Youth Combo 48",
                "Youth",
                48.00,
                "40GB",
                "Unlimited",
                "Unlimited",
                List.of("Youth discount", "Device subsidy eligible", "5G ready", "Social media data free"),
                24,
                true
        ));

        // Family Plans
        planList.add(new MobilePlan(
                "family-combo-158",
                "Family Combo 158",
                "Family",
                158.00,
                "200GB (Shared)",
                "Unlimited",
                "Unlimited",
                List.of("Up to 4 lines", "5G ready", "Shared data pool", "Family location sharing", "Parental controls"),
                24,
                true
        ));

        return planList;
    }
}
