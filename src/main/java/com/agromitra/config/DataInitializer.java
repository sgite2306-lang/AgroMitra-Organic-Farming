package com.agromitra.config;

import com.agromitra.entity.AdminUser;
import com.agromitra.entity.CropGuidance;
import com.agromitra.entity.OrganicFertilizer;
import com.agromitra.entity.PestControl;
import com.agromitra.entity.SustainableTechnique;
import com.agromitra.repository.AdminUserRepository;
import com.agromitra.repository.CropGuidanceRepository;
import com.agromitra.repository.FertilizerRepository;
import com.agromitra.repository.PestControlRepository;
import com.agromitra.repository.TechniqueRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private static final Map<String, String> FERTILIZER_IMAGES = Map.of(
            "Vermicompost", "/assets/images/fertilizers/vermicompost.jpg",
            "Panchagavya", "/assets/images/fertilizers/panchagavya.jpg",
            "Jeevamrut", "/assets/images/fertilizers/jeevamrut.jpg",
            "Neem Cake", "/assets/images/fertilizers/neem-cake.jpg",
            "Rhizobium Biofertilizer", "/assets/images/fertilizers/rhizobium.jpg",
            "Sunhemp Green Manure", "/assets/images/fertilizers/sunhemp.jpg"
    );

    private static final Map<String, String> PEST_IMAGES = Map.of(
            "Neem Oil Spray", "/assets/images/pest-control/neem-oil.jpg",
            "Trichogramma Egg Parasitoid", "/assets/images/pest-control/trichogramma.jpg",
            "Garlic-Chili Extract", "/assets/images/pest-control/garlic-chili.jpg",
            "Yellow Sticky Traps", "/assets/images/pest-control/yellow-sticky-traps.jpg",
            "Marigold Trap Cropping", "/assets/images/pest-control/marigold-trap.jpg",
            "Bacillus thuringiensis (Bt) Spray", "/assets/images/pest-control/bt-spray.jpg"
    );

    private static final Map<String, String> TECHNIQUE_IMAGES = Map.of(
            "Drip Irrigation", "/assets/images/techniques/drip-irrigation.jpg",
            "Organic Mulching", "/assets/images/techniques/mulching.jpg",
            "Crop Rotation", "/assets/images/techniques/crop-rotation.jpg",
            "Intercropping", "/assets/images/techniques/intercropping.jpg",
            "Zero-Tillage Farming", "/assets/images/techniques/zero-tillage.jpg",
            "Rainwater Harvesting & Farm Ponds", "/assets/images/techniques/rainwater-harvesting.jpg"
    );

    private static final Map<String, String> CROP_IMAGES = Map.of(
            "Rice (Paddy)", "/assets/images/crops/rice.jpg",
            "Wheat", "/assets/images/crops/wheat.jpg",
            "Tomato", "/assets/images/crops/tomato.jpg",
            "Chickpea (Gram)", "/assets/images/crops/chickpea.jpg",
            "Onion", "/assets/images/crops/onion.jpg",
            "Mango", "/assets/images/crops/mango.jpg",
            "Chilli", "/assets/images/crops/chilli.jpg",
            "Groundnut", "/assets/images/crops/groundnut.jpg"
    );

    private final AdminUserRepository adminUserRepository;
    private final FertilizerRepository fertilizerRepository;
    private final PestControlRepository pestControlRepository;
    private final TechniqueRepository techniqueRepository;
    private final CropGuidanceRepository cropGuidanceRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${agromitra.admin.username:}")
    private String adminUsername;

    @Value("${agromitra.admin.password:}")
    private String adminPassword;

    @Value("${agromitra.admin.full-name:AgroMitra Administrator}")
    private String adminFullName;

    public DataInitializer(AdminUserRepository adminUserRepository,
                           FertilizerRepository fertilizerRepository,
                           PestControlRepository pestControlRepository,
                           TechniqueRepository techniqueRepository,
                           CropGuidanceRepository cropGuidanceRepository,
                           PasswordEncoder passwordEncoder) {
        this.adminUserRepository = adminUserRepository;
        this.fertilizerRepository = fertilizerRepository;
        this.pestControlRepository = pestControlRepository;
        this.techniqueRepository = techniqueRepository;
        this.cropGuidanceRepository = cropGuidanceRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        seedAdminUser();
        seedFertilizers();
        seedPestControls();
        seedTechniques();
        seedCropGuidance();
        upgradeGenericPlaceholderImages();
    }

    private void seedAdminUser() {
        // Never silently overwrite an existing administrator account
        if (adminUserRepository.count() > 0) {
            log.info("Existing administrator account detected; skipping initial admin bootstrap.");
            return;
        }

        String username = adminUsername == null ? "" : adminUsername.trim();
        String password = adminPassword == null ? "" : adminPassword;

        if (username.isEmpty() || password.isBlank()) {
            throw new IllegalStateException(
                    "Initial administrator credentials are missing. "
                            + "Set ADMIN_USERNAME and ADMIN_PASSWORD environment variables (or configure "
                            + "agromitra.admin.username and agromitra.admin.password in application-local.properties) "
                            + "before starting AgroMitra with an empty admin_users table."
            );
        }
        if (password.length() < 10) {
            throw new IllegalStateException(
                    "Initial ADMIN_PASSWORD must be at least 10 characters long."
            );
        }
        if (password.equalsIgnoreCase(username)) {
            throw new IllegalStateException(
                    "Initial ADMIN_PASSWORD must not match ADMIN_USERNAME."
            );
        }

        adminUserRepository.save(new AdminUser(
                username,
                passwordEncoder.encode(password),
                adminFullName,
                "ADMIN"
        ));
        log.info("Created initial administrator account '{}'", username);
    }

    private void seedFertilizers() {
        if (fertilizerRepository.count() > 0) {
            return;
        }
        List<OrganicFertilizer> items = List.of(
                createFertilizer("Vermicompost", "Compost",
                        "Nutrient-rich organic manure produced by earthworms decomposing farm and kitchen waste into fine, dark humus.",
                        "Decomposed cow dung, dry crop residue, vegetable peels, and Eisenia fetida (red wigglers).",
                        "1. Layer dry leaves and cow dung in a shaded pit (40–50% moisture).\n2. Release earthworms after initial heat subsides.\n3. Cover with moist gunny bags and sprinkle water every 2–3 days.\n4. Harvest dark, odorless granular compost after 45–60 days.",
                        "2–3 tonnes per acre as basal soil application before sowing, or 250 g per plant around root zone.",
                        "Improves soil porosity, boosts water retention, supplies balanced NPK plus micronutrients, and activates beneficial soil microbes.",
                        "Vegetables, Tomato, Chilli, Rice, Fruits, Ornamentals"),
                createFertilizer("Panchagavya", "Liquid",
                        "Traditional fermented bio-enhancer prepared from five cow-based organic products to promote vigorous plant growth and immunity.",
                        "Fresh cow dung (5 kg), cow urine (3 L), cow milk (2 L), curd (2 L), ghee (500 g), jaggery (3 kg), and ripe bananas (12).",
                        "1. Mix cow dung and ghee thoroughly in a wide-mouth container and keep for 3 days.\n2. Add cow urine and water; stir twice daily for 15 days.\n3. Mix in milk, curd, jaggery, and mashed bananas.\n4. Stir daily for another 15 days; strain through muslin cloth before spraying.",
                        "3% foliar spray (300 ml per 10 L water) every 15 days during vegetative and flowering stages.",
                        "Enhances flowering, increases root mass, strengthens plant resistance to foliar diseases, and improves fruit sweetness.",
                        "Rice, Wheat, Tomato, Mango, Banana, Chilli"),
                createFertilizer("Jeevamrut", "Liquid",
                        "Low-cost microbial liquid culture that rapidly multiplies native soil bacteria, fungi, and earthworm activity.",
                        "Cow dung (10 kg), cow urine (10 L), jaggery (2 kg), pulse flour/besan (2 kg), handful of undisturbed fertile soil, and water (200 L).",
                        "1. Combine cow dung, urine, jaggery, pulse flour, and fertile soil inside a 200 L shaded drum.\n2. Fill with clean water and stir clockwise for 5 minutes.\n3. Cover with a breathable jute sack.\n4. Stir twice daily for 48–72 hours until fermentation completes; use within 7 days.",
                        "200 L per acre applied with irrigation water every 15–21 days.",
                        "Rejuvenates exhausted soils, mobilizes locked phosphorus and potash, and virtually eliminates synthetic starter fertilizer need.",
                        "Rice, Wheat, Pulses, Sugarcane, Groundnut, Vegetables"),
                createFertilizer("Neem Cake", "Mineral",
                        "Organic residual meal left after cold-pressing neem seeds, acting simultaneously as a slow-release nitrogen fertilizer and soil protectant.",
                        "100% pure cold-pressed Azadirachta indica seed cake.",
                        "1. Crush large cake chunks into a coarse powder.\n2. Mix well with topsoil or blend with farmyard manure (1:10 ratio) before field incorporation.\n3. Keep lightly moist after application to encourage gradual nutrient release.",
                        "150–250 kg per acre during land preparation, or 100–200 g per tree basin.",
                        "Supplies slow-release nitrogen (2–5%), suppresses root-knot nematodes and soil grubs, and slows nitrification losses.",
                        "Tomato, Chilli, Onion, Groundnut, Mango, Cotton"),
                createFertilizer("Rhizobium Biofertilizer", "Biofertilizer",
                        "Symbiotic nitrogen-fixing bacterial inoculant specifically tailored for leguminous crops to capture atmospheric nitrogen.",
                        "Crop-specific Rhizobium bacterial culture blended in sterile lignite or charcoal carrier.",
                        "1. Dissolve 100 g jaggery in 500 ml warm water and cool completely.\n2. Mix 200 g Rhizobium culture into the sticky syrup to form a smooth slurry.\n3. Coat 10 kg legume seeds evenly without cracking seed coats.\n4. Shade-dry for 30 minutes and sow the same day.",
                        "200 g culture per 10 kg seed as seed treatment before sowing.",
                        "Fixes 40–100 kg atmospheric nitrogen per hectare naturally, improves pod set, and enriches soil fertility for the next cereal crop.",
                        "Chickpea, Soybean, Groundnut, Pigeon Pea, Lentil"),
                createFertilizer("Sunhemp Green Manure", "Green Manure",
                        "Fast-growing leguminous cover crop grown and ploughed into the soil before flowering to build rich organic matter.",
                        "Sunhemp (Crotalaria juncea) or Dhaincha seeds (20–25 kg/acre).",
                        "1. Broadcast seeds densely after light tillage ahead of the main crop.\n2. Maintain moderate moisture for 35–45 days until early bud stage.\n3. Cut and incorporate green biomass into the top 15 cm of moist soil.\n4. Wait 10–15 days for decomposition before transplanting or sowing.",
                        "Sow 20–25 kg seed per acre; yields roughly 8–12 tonnes fresh green biomass per acre.",
                        "Adds organic carbon, suppresses weeds, prevents erosion, and boosts soil moisture-holding capacity dramatically.",
                        "Rice, Wheat, Sugarcane, Maize, Onion")
        );
        fertilizerRepository.saveAll(items);
        log.info("Seeded {} organic fertilizers", items.size());
    }

    private void seedPestControls() {
        if (pestControlRepository.count() > 0) {
            return;
        }
        List<PestControl> items = List.of(
                createPestControl("Neem Oil Spray", "Aphids, whiteflies, thrips, mites, leaf miners", "Botanical",
                        "Broad-spectrum botanical contact and anti-feedant spray containing azadirachtin that disrupts insect feeding and molting.",
                        "Cold-pressed neem oil (5 ml), mild liquid soap or soapnut extract (2 ml), and water (1 L).",
                        "1. Dissolve the mild liquid soap in lukewarm water first to create an emulsifier.\n2. Slowly stir in cold-pressed neem oil until milky and fully emulsified.\n3. Top up with water to 1 L and shake well before filling the sprayer.",
                        "Spray thoroughly on leaf undersides in early morning or late evening every 7–10 days.",
                        "Never apply under harsh midday sun to avoid leaf burn. Avoid spraying open blooms when honeybees are foraging.",
                        "High control on soft-bodied sucking pests within 48–72 hours of repeated spraying."),
                createPestControl("Trichogramma Egg Parasitoid", "Stem borers, fruit borers, bollworms, leaf folders", "Biological",
                        "Beneficial micro-wasps released via Tricho-cards that parasitize moth eggs before caterpillars can hatch and damage crops.",
                        "Freshly parasitized Trichogramma chilonis or T. japonicum egg cards (20,000 eggs per card).",
                        "1. Procure verified Tricho-cards from an agricultural bio-control lab.\n2. Cut each card into 6–8 equal strips along the marked lines.\n3. Keep strips shaded and dry until field release at dusk.",
                        "Staple strips face-down beneath canopy leaves at 1–2 cards per acre; repeat 3–4 times at 7-day intervals.",
                        "Do not spray chemical or strong botanical insecticides within 7 days before or after card placement.",
                        "Reduces borer egg hatch by 60–80% while preserving beneficial predators and pollinators."),
                createPestControl("Garlic-Chili Extract", "Caterpillars, aphids, beetles, whiteflies", "Botanical",
                        "Pungent homemade organic deterrent spray effective against early-stage chewing and sucking pests in kitchen gardens and farms.",
                        "Fresh garlic cloves (100 g), hot green chilies (50 g), mild liquid soap (5 ml), and water (10 L).",
                        "1. Crush garlic and chilies into a fine paste and soak overnight in 500 ml water.\n2. Strain firmly through doubled muslin cloth to prevent nozzle clogging.\n3. Dilute extract with 9.5 L water and stir in mild soap as a sticker.",
                        "Apply evenly to infested foliage at dusk every 5–7 days until pest pressure drops.",
                        "Wear gloves and eye protection during crushing and spraying. Test on 2–3 leaves before full-field spray.",
                        "Best as a preventive repellent and knockdown spray for light-to-moderate infestations."),
                createPestControl("Yellow Sticky Traps", "Whiteflies, aphids, fungus gnats, leaf miners", "Physical Trap",
                        "Non-toxic bright yellow boards coated with waterproof adhesive that attract and physically capture flying sucking pests.",
                        "Bright yellow plastic sheets or recycled cards coated with castor oil, white grease, or commercial non-drying glue.",
                        "1. Cut yellow sheets into 20 x 25 cm panels.\n2. Punch two top holes for twine hanging.\n3. Coat both sides lightly and evenly with sticky oil or trap adhesive.",
                        "Hang vertically just above the crop canopy at 8–12 traps per acre; clean and re-coat every 2 weeks.",
                        "Keep traps away from main pathways to prevent accidental sticking. Replace once 60% covered.",
                        "Excellent monitoring and mass-trapping tool; reduces early whitefly viral transmission."),
                createPestControl("Marigold Trap Cropping", "Tomato fruit borer, root-knot nematodes, aphids", "Cultural",
                        "Companion planting of African marigold around vegetable fields to lure egg-laying pests and suppress harmful soil nematodes.",
                        "African marigold (Tagetes erecta) seedlings or seeds.",
                        "1. Raise marigold seedlings 15–20 days earlier so they flower as the main crop sets buds.\n2. Plant 1 border row of marigold around the field perimeter or 1 row for every 14–16 main crop rows.",
                        "Maintain marigold plants through flowering; hand-pick infested marigold buds and destroy outside the field.",
                        "Remove heavily bored trap flowers promptly so pests do not migrate to the main crop.",
                        "Lowers tomato fruit borer damage significantly and attracts hoverflies and pollinators."),
                createPestControl("Bacillus thuringiensis (Bt) Spray", "Diamondback moth, cabbage looper, tomato fruit worm", "Biological",
                        "Naturally occurring soil bacterium producing targeted proteins toxic strictly to lepidopteran caterpillars after ingestion.",
                        "Wettable Bt kurstaki powder (1.5–2 g per L water) and a natural spreader-sticker.",
                        "1. Measure recommended Bt dose into a small bucket of clean, non-chlorinated water.\n2. Stir into a smooth paste and dilute to full sprayer tank volume.\n3. Use the prepared spray solution immediately.",
                        "Spray onto young leaf surfaces and undersides during early evening when caterpillars actively feed.",
                        "Store Bt powder in a cool, dry place away from direct UV light. Completely safe for bees, fish, and humans.",
                        "Stops caterpillar feeding within hours; peak mortality occurs in 2–4 days on early instars.")
        );
        pestControlRepository.saveAll(items);
        log.info("Seeded {} natural pest controls", items.size());
    }

    private void seedTechniques() {
        if (techniqueRepository.count() > 0) {
            return;
        }
        List<SustainableTechnique> items = List.of(
                createTechnique("Drip Irrigation", "Water Management",
                        "Precision low-pressure irrigation network delivering water and liquid organic nutrients directly to plant root zones.",
                        "1. Map field rows, slope, and water source pressure.\n2. Install a main PVC line, screen/disc filter, and Venturi injector for Jeevamrut.\n3. Lay lateral drip pipes with emitters spaced according to crop planting distance.\n4. Flush ends monthly to clear silt and maintain even emitter flow.",
                        "Saves 40–60% irrigation water, drastically reduces weed germination between rows, lowers fungal leaf disease, and increases yield uniformity.",
                        "Overhead tank or pump, screen filter, PVC sub-main pipes, drip laterals with emitters.",
                        "Year-Round"),
                createTechnique("Organic Mulching", "Soil Health",
                        "Covering bare soil around crops with dry biomass such as paddy straw, dry leaves, or sugarcane trash to lock in moisture.",
                        "1. Weed and irrigate the field bed thoroughly before applying mulch.\n2. Spread a 5–8 cm uniform layer of dry straw, leaves, or husks between crop rows.\n3. Keep mulch 3–5 cm away from tender plant stems to prevent collar rot.\n4. Top up thin patches mid-season as lower layers decompose into humus.",
                        "Cuts evaporation by up to 50%, regulates root temperature, suppresses annual weeds naturally, and continuously feeds soil microbes.",
                        "Dry paddy straw, sugarcane trash, shredded pruning waste, or dry forest leaves.",
                        "Year-Round (especially summer & dry spells)"),
                createTechnique("Crop Rotation", "Cropping System",
                        "Planned sequence of alternating crop families (e.g., cereal to legume to vegetable) across seasons on the same plot.",
                        "1. Divide farmland into 3–4 rotation blocks based on crop family.\n2. Follow heavy nitrogen feeders (rice, tomato, wheat) with nitrogen-fixing legumes (chickpea, groundnut).\n3. Rotate deep-rooted crops with shallow-rooted crops to utilize distinct soil layers.\n4. Maintain a simple seasonal logbook to avoid repeating the same family for 2–3 cycles.",
                        "Breaks pest and soil-borne disease cycles naturally, restores balanced soil fertility, and improves farm resilience against weather shocks.",
                        "Crop-cycle planning logbook and diverse certified organic seeds.",
                        "Year-Round (Kharif, Rabi, Zaid)"),
                createTechnique("Intercropping", "Biodiversity",
                        "Growing two or more complementary crops together in distinct rows to maximize sunlight, nutrients, and beneficial insects.",
                        "1. Pair tall, deep-rooted crops with shorter, shade-tolerant legumes (e.g., maize + beans, tomato + onion).\n2. Establish simple row ratios such as 2:1 or 4:2 for easy weeding and harvest.\n3. Apply organic compost suited to both partner crops.\n4. Stagger sowing slightly if one crop matures much faster.",
                        "Boosts total land output by 15–30%, confuses specialist insect pests, shades soil against moisture loss, and diversifies farmer income.",
                        "Compatible seeds for primary and companion crops plus basic line markers.",
                        "Kharif & Rabi"),
                createTechnique("Zero-Tillage Farming", "Soil Health",
                        "Minimum soil-disturbance planting system where seeds are placed directly through retained crop residue without deep ploughing.",
                        "1. Retain previous crop stubble or cut residue cleanly across the field surface.\n2. Sow the next crop directly using a zero-till seed drill or manual jab planter.\n3. Manage early weeds with organic mulching or shallow mechanical slicing.\n4. Monitor earthworm channels and soil moisture improvements each season.",
                        "Preserves soil structure and fungal networks, cuts tractor fuel and labor costs by 30–50%, prevents erosion, and sequesters soil carbon.",
                        "Zero-till planter or hand dibbler, retained crop residue.",
                        "Rabi & Kharif"),
                createTechnique("Rainwater Harvesting & Farm Ponds", "Water Management",
                        "Capturing seasonal monsoon runoff via contour bunds and lined farm ponds to recharge groundwater and buffer dry spells.",
                        "1. Survey natural drainage slope to locate the lowest water-gathering corner.\n2. Excavate a sloped farm pond sized to farm acreage with inlet silt trap.\n3. Line porous soils with clay compaction or pond liner to minimize seepage.\n4. Stabilize pond bunds with vetiver grass or fodder trees to prevent erosion.",
                        "Ensures supplemental irrigation during critical flowering stages, raises local borewell water tables, and prevents fertile topsoil loss.",
                        "Excavation equipment, silt trap stones, optional HDPE liner, vetiver slips.",
                        "Pre-Monsoon Setup / Year-Round Use")
        );
        techniqueRepository.saveAll(items);
        log.info("Seeded {} sustainable techniques", items.size());
    }

    private void seedCropGuidance() {
        if (cropGuidanceRepository.count() > 0) {
            return;
        }
        Map<String, OrganicFertilizer> fertByName = fertilizerRepository.findAll().stream()
                .collect(Collectors.toMap(OrganicFertilizer::getName, Function.identity(), (a, b) -> a));
        Map<String, PestControl> pestByName = pestControlRepository.findAll().stream()
                .collect(Collectors.toMap(PestControl::getName, Function.identity(), (a, b) -> a));

        List<CropGuidance> items = List.of(
                createCrop("Rice (Paddy)", "Cereal", "Kharif",
                        "Clay loam to heavy clay with good water-holding capacity (pH 5.5–7.0)",
                        "High (1200–1500 mm; AWD intermittent flooding saves water)",
                        "20 x 20 cm (SRI method: 25 x 25 cm)", 125,
                        "Apply 2.5 tonnes/acre vermicompost plus green manure before puddling. Drench Jeevamrut at 200 L/acre every 15 days through tillering, followed by 3% Panchagavya spray at panicle initiation.",
                        "Release Trichogramma egg cards at 30, 40, and 50 DAT against stem borer and leaf folder. Install light traps and maintain clean bunds.",
                        "Harvest when 80–85% of panicle grains turn golden-yellow and moisture is around 20%. Dry thoroughly to 13% moisture before storage.",
                        fertByName.get("Jeevamrut"), pestByName.get("Trichogramma Egg Parasitoid")),
                createCrop("Wheat", "Cereal", "Rabi",
                        "Well-drained fertile loam or clay loam (pH 6.0–7.5)",
                        "Moderate (450–600 mm; 4–5 timely irrigations at CRI, tillering, flowering, milking)",
                        "20–22 cm row spacing", 120,
                        "Incorporate 2 tonnes/acre vermicompost and 150 kg/acre neem cake at final ploughing. Apply Jeevamrut at crown root initiation (21 DAS) and again at booting stage.",
                        "Practice crop rotation with chickpea or sunhemp to break rust and termite cycles. Spray neem oil if aphids appear near earheads.",
                        "Harvest when grains are hard, golden, and stalk straw becomes brittle (12–14% grain moisture). Store in dry, airtight bins with dried neem leaves.",
                        fertByName.get("Vermicompost"), pestByName.get("Neem Oil Spray")),
                createCrop("Tomato", "Vegetable", "Year-Round",
                        "Well-drained sandy loam rich in organic matter (pH 6.0–6.8)",
                        "Moderate (drip irrigation daily or alternate days; avoid overhead wetting)",
                        "60 x 45 cm (staked indeterminates: 90 x 45 cm)", 95,
                        "Apply 3 tonnes/acre vermicompost and 200 kg/acre neem cake at bed preparation. Fertigate with Jeevamrut every 15 days and apply 3% Panchagavya spray at flowering and fruit set.",
                        "Plant marigold border trap crops against fruit borer and nematodes. Hang yellow sticky traps for whiteflies and spray neem oil or Bt if larvae emerge.",
                        "Pick fruits at breaker stage (light pink tint) for market transport or deep red for fresh consumption. Harvest every 2–3 days during peak flush.",
                        fertByName.get("Panchagavya"), pestByName.get("Marigold Trap Cropping")),
                createCrop("Chickpea (Gram)", "Pulse", "Rabi",
                        "Well-drained sandy loam to black cotton soil (pH 6.0–8.0)",
                        "Low (250–350 mm; drought-tolerant, 1–2 protective irrigations at branching & podding)",
                        "30 x 10 cm", 105,
                        "Treat seeds with Rhizobium biofertilizer (200 g/10 kg seed) before sowing. Add 1 tonne/acre vermicompost as basal dose; avoid excessive nitrogen.",
                        "Install bird perches (10–15/acre) and pheromone traps to monitor Helicoverpa pod borer. Spray Bt kurstaki at early podding if young caterpillars appear.",
                        "Harvest when lower pods turn brown, seeds rattle firmly inside, and leaves drop. Dry plants in sun for 2–3 days before threshing.",
                        fertByName.get("Rhizobium Biofertilizer"), pestByName.get("Bacillus thuringiensis (Bt) Spray")),
                createCrop("Onion", "Vegetable", "Rabi",
                        "Loose, friable, well-drained loam rich in humus (pH 6.0–7.0)",
                        "Moderate (light frequent irrigation every 5–7 days; stop 12 days before harvest)",
                        "15 x 10 cm", 115,
                        "Apply 2.5 tonnes/acre well-rotted vermicompost plus 150 kg/acre neem cake during raised-bed preparation. Apply Jeevamrut at 20, 40, and 60 days after transplanting.",
                        "Rotate onion away from garlic for 2 years to prevent purple blotch. Place sticky traps and spray neem oil weekly if thrips silver the leaves.",
                        "Harvest when 50–70% of plant tops naturally bend over and dry. Cure bulbs in partial shade for 7–10 days before trimming neck to 2.5 cm.",
                        fertByName.get("Neem Cake"), pestByName.get("Neem Oil Spray")),
                createCrop("Mango", "Fruit", "Year-Round",
                        "Deep, well-drained alluvial or red laterite loam (pH 5.5–7.5)",
                        "Low-to-Moderate (dry spell before flowering; regular basin drip during fruit development)",
                        "8 x 8 m (high-density: 5 x 5 m)", 180,
                        "Apply 15–20 kg vermicompost and 1–2 kg neem cake per mature tree ring post-harvest before monsoon. Spray 3% Panchagavya prior to panicle emergence and at pea-sized fruit stage.",
                        "Prune crowded interior branches for airflow. Hang pheromone fruit-fly traps and apply neem oil spray early morning against hoppers and mealybugs.",
                        "Harvest mature fruits with 1 cm stem attached when shoulders rise above the stem base. Ripen organically in straw-lined ventilated crates.",
                        fertByName.get("Panchagavya"), pestByName.get("Neem Oil Spray")),
                createCrop("Chilli", "Spice", "Kharif",
                        "Fertile, well-drained sandy loam to black loam (pH 6.0–7.0)",
                        "Moderate (drip irrigation prevents blossom drop and collar rot)",
                        "60 x 45 cm", 130,
                        "Enrich beds with 2.5 tonnes/acre vermicompost and 200 kg/acre neem cake. Provide foliar Panchagavya (3%) at 30, 50, and 70 DAT for vibrant flowering.",
                        "Deploy yellow sticky traps early to intercept thrips and mites causing leaf curl. Alternate garlic-chili extract and neem oil sprays every 7 days.",
                        "Begin green chilli picking 65–75 days after transplanting; allow fruits to mature fully bright red for dry spice harvesting.",
                        fertByName.get("Vermicompost"), pestByName.get("Garlic-Chili Extract")),
                createCrop("Groundnut", "Oilseed", "Kharif",
                        "Light, friable sandy loam or red loamy soil for easy peg penetration (pH 6.0–7.0)",
                        "Low-to-Moderate (450–600 mm; critical irrigation at flowering, pegging, and pod fill)",
                        "30 x 10 cm", 110,
                        "Treat seed kernels carefully with Rhizobium biofertilizer before sowing. Apply 1.5 tonnes/acre vermicompost and 150 kg/acre neem cake; avoid deep compaction.",
                        "Intercrop 1 row of pearl millet or maize per 6–8 rows of groundnut to limit thrips and leaf miner spread. Use sticky traps and neem oil if needed.",
                        "Harvest when inner pod shells turn dark brownish-black and kernels appear plump and pink. Shade-dry pods cleanly to prevent aflatoxin mold.",
                        fertByName.get("Rhizobium Biofertilizer"), pestByName.get("Yellow Sticky Traps"))
        );
        cropGuidanceRepository.saveAll(items);
        log.info("Seeded {} crop guides", items.size());
    }

    /**
     * Upgrades existing seeded records that still point to legacy generic SVG placeholders
     * without overwriting any custom image URLs uploaded by administrators.
     */
    private void upgradeGenericPlaceholderImages() {
        fertilizerRepository.findAll().forEach(f -> {
            String target = FERTILIZER_IMAGES.get(f.getName());
            if (target != null && "/assets/images/fertilizer.svg".equals(f.getImageUrl())) {
                f.setImageUrl(target);
                fertilizerRepository.save(f);
            }
        });
        pestControlRepository.findAll().forEach(p -> {
            String target = PEST_IMAGES.get(p.getName());
            if (target != null && "/assets/images/pest-control.svg".equals(p.getImageUrl())) {
                p.setImageUrl(target);
                pestControlRepository.save(p);
            }
        });
        techniqueRepository.findAll().forEach(t -> {
            String target = TECHNIQUE_IMAGES.get(t.getTitle());
            if (target != null && "/assets/images/technique.svg".equals(t.getImageUrl())) {
                t.setImageUrl(target);
                techniqueRepository.save(t);
            }
        });
        cropGuidanceRepository.findAll().forEach(c -> {
            String target = CROP_IMAGES.get(c.getCropName());
            if (target != null && "/assets/images/crop.svg".equals(c.getImageUrl())) {
                c.setImageUrl(target);
                cropGuidanceRepository.save(c);
            }
        });
    }

    private OrganicFertilizer createFertilizer(String name, String category, String description,
                                               String ingredients, String prep, String rate,
                                               String benefits, String crops) {
        OrganicFertilizer f = new OrganicFertilizer();
        f.setName(name);
        f.setCategory(category);
        f.setDescription(description);
        f.setIngredients(ingredients);
        f.setPreparationMethod(prep);
        f.setApplicationRate(rate);
        f.setBenefits(benefits);
        f.setBestForCrops(crops);
        f.setImageUrl(FERTILIZER_IMAGES.getOrDefault(name, "/assets/images/fertilizer.svg"));
        return f;
    }

    private PestControl createPestControl(String name, String target, String category,
                                          String description, String ingredients, String prep,
                                          String appMethod, String precautions, String notes) {
        PestControl p = new PestControl();
        p.setName(name);
        p.setPestTarget(target);
        p.setCategory(category);
        p.setDescription(description);
        p.setIngredients(ingredients);
        p.setPreparationMethod(prep);
        p.setApplicationMethod(appMethod);
        p.setPrecautions(precautions);
        p.setEffectivenessNotes(notes);
        p.setImageUrl(PEST_IMAGES.getOrDefault(name, "/assets/images/pest-control.svg"));
        return p;
    }

    private SustainableTechnique createTechnique(String title, String category, String summary,
                                                 String steps, String benefits, String resources,
                                                 String season) {
        SustainableTechnique t = new SustainableTechnique();
        t.setTitle(title);
        t.setCategory(category);
        t.setSummary(summary);
        t.setDetailedSteps(steps);
        t.setBenefits(benefits);
        t.setResourceRequirements(resources);
        t.setSeasonApplicability(season);
        t.setImageUrl(TECHNIQUE_IMAGES.getOrDefault(title, "/assets/images/technique.svg"));
        return t;
    }

    private CropGuidance createCrop(String name, String type, String season, String soil,
                                    String water, String spacing, int durationDays,
                                    String nutrients, String pestTips, String harvest,
                                    OrganicFertilizer fert, PestControl pest) {
        CropGuidance c = new CropGuidance();
        c.setCropName(name);
        c.setCropType(type);
        c.setSeason(season);
        c.setSoilType(soil);
        c.setWaterRequirement(water);
        c.setSpacing(spacing);
        c.setDurationDays(durationDays);
        c.setOrganicNutrientPlan(nutrients);
        c.setPestManagementTips(pestTips);
        c.setHarvestNotes(harvest);
        c.setRecommendedFertilizer(fert);
        c.setRecommendedPestControl(pest);
        c.setImageUrl(CROP_IMAGES.getOrDefault(name, "/assets/images/crop.svg"));
        return c;
    }
}
