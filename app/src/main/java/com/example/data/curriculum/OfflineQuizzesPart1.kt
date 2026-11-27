package com.example.data.curriculum

internal val quizzesPart1: List<QuizQuestion> = listOf(
    // ==================== ARITHMETIC & NUMBER THEORY ====================
    QuizQuestion(
        id = "arith_1",
        subject = MathSubject.ARITHMETIC,
        difficulty = Difficulty.EASY,
        prompt = "What is the greatest common divisor (GCD) of 84 and 126?",
        options = listOf("21", "42", "14", "28"),
        correctIndex = 1,
        steps = listOf(
            SolutionStep(1, "Prime factorize 84", "84 = 2² × 3 × 7", "Divide 84 repeatedly by prime factors: 84 = 4 × 21 = 2² × 3 × 7."),
            SolutionStep(2, "Prime factorize 126", "126 = 2 × 3² × 7", "Break down 126: 126 = 2 × 63 = 2 × 9 × 7 = 2 × 3² × 7."),
            SolutionStep(3, "Multiply lowest shared powers", "GCD = 2¹ × 3¹ × 7¹ = 42", "Take the smallest exponent for each common prime: 2 × 3 × 7 = 42.")
        ),
        keyTakeaway = "The GCD multiplies every prime factor shared by both numbers using the smallest exponent."
    ),
    QuizQuestion(
        id = "arith_2",
        subject = MathSubject.ARITHMETIC,
        difficulty = Difficulty.EASY,
        prompt = "A jacket originally costs $80 and is discounted by 25%, then taxed by 10% on the sale price. What is the final price?",
        options = listOf("$66.00", "$68.00", "$62.00", "$72.00"),
        correctIndex = 0,
        steps = listOf(
            SolutionStep(1, "Apply 25% discount", "80 × (1 - 0.25) = 80 × 0.75 = $60", "Subtract 25% of $80 ($20) from the original price to get $60."),
            SolutionStep(2, "Apply 10% tax on sale price", "60 × (1 + 0.10) = 60 × 1.10 = $66.00", "Multiply the $60 discounted price by 1.10 to include 10% sales tax.")
        ),
        keyTakeaway = "Sequential percentage changes multiply consecutively: 0.75 × 1.10 = 0.825 of the original price."
    ),
    QuizQuestion(
        id = "arith_3",
        subject = MathSubject.ARITHMETIC,
        difficulty = Difficulty.MEDIUM,
        prompt = "What is the remainder when 7⁴ is divided by 10?",
        options = listOf("7", "9", "1", "3"),
        correctIndex = 2,
        steps = listOf(
            SolutionStep(1, "Find cyclic units digits of powers of 7", "7¹ ≡ 7, 7² ≡ 9, 7³ ≡ 3, 7⁴ ≡ 1 (mod 10)", "Modulo 10 simply tracks the last digit of each power."),
            SolutionStep(2, "Verify 7² = 49", "49 × 49 = 2401", "7⁴ = (7²)² = 49² = 2401, whose units digit is 1.")
        ),
        keyTakeaway = "Powers of integers mod 10 cycle every 4 steps at most."
    ),
    QuizQuestion(
        id = "arith_4",
        subject = MathSubject.ARITHMETIC,
        difficulty = Difficulty.MEDIUM,
        prompt = "Simplify the ratio (3/4) : (5/6) into its simplest whole-number form.",
        options = listOf("9 : 10", "5 : 8", "3 : 5", "18 : 15"),
        correctIndex = 0,
        steps = listOf(
            SolutionStep(1, "Find LCM of denominators 4 and 6", "LCM(4, 6) = 12", "Multiplying both parts of a ratio by the same nonzero constant preserves it."),
            SolutionStep(2, "Multiply both fractions by 12", "(3/4 × 12) : (5/6 × 12) = 9 : 10", "Since 9 and 10 share no common factor > 1, 9 : 10 is fully simplified.")
        ),
        keyTakeaway = "Clear fraction denominators in ratios by multiplying all terms by their LCM."
    ),
    QuizQuestion(
        id = "arith_5",
        subject = MathSubject.ARITHMETIC,
        difficulty = Difficulty.HARD,
        prompt = "How many positive divisors does 360 have?",
        options = listOf("18", "24", "20", "30"),
        correctIndex = 1,
        steps = listOf(
            SolutionStep(1, "Prime factorize 360", "360 = 2³ × 3² × 5¹", "360 = 36 × 10 = (2² × 3²) × (2 × 5) = 2³ × 3² × 5¹."),
            SolutionStep(2, "Apply the divisor count formula", "τ(360) = (3 + 1)(2 + 1)(1 + 1)", "Add 1 to each prime exponent and multiply the results."),
            SolutionStep(3, "Compute product", "4 × 3 × 2 = 24", "There are exactly 24 positive divisors of 360.")
        ),
        keyTakeaway = "For n = p₁^a · p₂^b · ..., total divisors = (a+1)(b+1)..."
    ),

    // ==================== ALGEBRA ====================
    QuizQuestion(
        id = "alg_1",
        subject = MathSubject.ALGEBRA,
        difficulty = Difficulty.EASY,
        prompt = "Solve for x: 3(2x - 4) = 2x + 8",
        options = listOf("x = 5", "x = 4", "x = 2", "x = 6"),
        correctIndex = 0,
        steps = listOf(
            SolutionStep(1, "Distribute 3 on the left side", "6x - 12 = 2x + 8", "Multiply 3 by both 2x and -4."),
            SolutionStep(2, "Collect x terms on the left", "6x - 2x = 8 + 12  ⇒  4x = 20", "Subtract 2x and add 12 to both sides."),
            SolutionStep(3, "Divide by 4", "x = 20 / 4 = 5", "Check: 3(10 - 4) = 18 and 2(5) + 8 = 18.")
        ),
        keyTakeaway = "Expand parentheses first, then isolate variable terms on one side and constants on the other."
    ),
    QuizQuestion(
        id = "alg_2",
        subject = MathSubject.ALGEBRA,
        difficulty = Difficulty.MEDIUM,
        prompt = "What are the roots of x² - 7x + 12 = 0?",
        options = listOf("x = 2, 6", "x = 3, 4", "x = -3, -4", "x = 1, 12"),
        correctIndex = 1,
        steps = listOf(
            SolutionStep(1, "Find two numbers multiplying to 12 and summing to -7", "(-3) × (-4) = 12, (-3) + (-4) = -7", "Use Vieta's product/sum factoring pattern for monic quadratics."),
            SolutionStep(2, "Factor the quadratic", "(x - 3)(x - 4) = 0", "Set each factor equal to zero."),
            SolutionStep(3, "Solve for x", "x = 3 or x = 4", "Both values satisfy the original equation.")
        ),
        keyTakeaway = "For x² + bx + c = 0, look for factor pairs of c that add to b."
    ),
    QuizQuestion(
        id = "alg_3",
        subject = MathSubject.ALGEBRA,
        difficulty = Difficulty.MEDIUM,
        prompt = "Solve for x: log₂(x + 3) = 4",
        options = listOf("x = 11", "x = 13", "x = 5", "x = 19"),
        correctIndex = 1,
        steps = listOf(
            SolutionStep(1, "Convert logarithmic form to exponential form", "x + 3 = 2⁴", "By definition, log_b(A) = C means A = b^C."),
            SolutionStep(2, "Evaluate 2⁴ and solve", "x + 3 = 16  ⇒  x = 13", "Check domain: x + 3 = 16 > 0, valid.")
        ),
        keyTakeaway = "Rewrite log_b(expr) = k as expr = b^k and verify the argument stays positive."
    ),
    QuizQuestion(
        id = "alg_4",
        subject = MathSubject.ALGEBRA,
        difficulty = Difficulty.MEDIUM,
        prompt = "Solve the system: x + y = 10 and 2x - y = 5",
        options = listOf("(5, 5)", "(4, 6)", "(6, 4)", "(3, 7)"),
        correctIndex = 0,
        steps = listOf(
            SolutionStep(1, "Add the two equations to eliminate y", "(x + y) + (2x - y) = 10 + 5", "The +y and -y terms cancel immediately."),
            SolutionStep(2, "Solve for x", "3x = 15  ⇒  x = 5", "Divide both sides by 3."),
            SolutionStep(3, "Substitute back to find y", "5 + y = 10  ⇒  y = 5", "Solution is (5, 5).")
        ),
        keyTakeaway = "Elimination is fastest when one variable already has opposite coefficients."
    ),
    QuizQuestion(
        id = "alg_5",
        subject = MathSubject.ALGEBRA,
        difficulty = Difficulty.HARD,
        prompt = "If f(x) = 2x + 3 and g(x) = x² - 1, what is f(g(3))?",
        options = listOf("19", "80", "17", "21"),
        correctIndex = 0,
        steps = listOf(
            SolutionStep(1, "Evaluate inner function g(3)", "g(3) = 3² - 1 = 9 - 1 = 8", "Always compute from the innermost function outward."),
            SolutionStep(2, "Substitute g(3) into f", "f(8) = 2(8) + 3 = 16 + 3 = 19", "f(g(3)) = 19.")
        ),
        keyTakeaway = "For composite functions f(g(x)), evaluate g(x) first and plug the result into f."
    ),

    // ==================== GEOMETRY ====================
    QuizQuestion(
        id = "geo_1",
        subject = MathSubject.GEOMETRY,
        difficulty = Difficulty.EASY,
        prompt = "A right triangle has legs of length 9 cm and 12 cm. What is the length of its hypotenuse?",
        options = listOf("15 cm", "18 cm", "21 cm", "14 cm"),
        correctIndex = 0,
        steps = listOf(
            SolutionStep(1, "Apply Pythagorean Theorem", "c² = a² + b² = 9² + 12²", "Substitute legs a = 9 and b = 12."),
            SolutionStep(2, "Compute sum of squares", "c² = 81 + 144 = 225", "Add 81 and 144."),
            SolutionStep(3, "Take positive square root", "c = √225 = 15 cm", "Notice 9-12-15 is a scaled 3-4-5 triple.")
        ),
        keyTakeaway = "Recognizing scaled Pythagorean triples like 3-4-5 (×3 = 9-12-15) saves time."
    ),
    QuizQuestion(
        id = "geo_2",
        subject = MathSubject.GEOMETRY,
        difficulty = Difficulty.EASY,
        prompt = "What is the area of a circle whose circumference is 10π cm?",
        options = listOf("25π cm²", "100π cm²", "50π cm²", "10π cm²"),
        correctIndex = 0,
        steps = listOf(
            SolutionStep(1, "Find the radius from circumference", "C = 2πr = 10π  ⇒  r = 5 cm", "Divide both sides by 2π."),
            SolutionStep(2, "Calculate area", "A = πr² = π(5²) = 25π cm²", "Square the radius and multiply by π.")
        ),
        keyTakeaway = "Always extract the radius r from C = 2πr before computing A = πr²."
    ),
    QuizQuestion(
        id = "geo_3",
        subject = MathSubject.GEOMETRY,
        difficulty = Difficulty.MEDIUM,
        prompt = "What is the sum of the interior angles of a regular octagon (8 sides)?",
        options = listOf("900°", "1080°", "1260°", "720°"),
        correctIndex = 1,
        steps = listOf(
            SolutionStep(1, "Use polygon interior angle sum formula", "S = (n - 2) × 180°", "An n-sided polygon splits into (n - 2) triangles."),
            SolutionStep(2, "Substitute n = 8", "S = (8 - 2) × 180° = 6 × 180° = 1080°", "Each interior angle in a regular octagon is 1080° / 8 = 135°.")
        ),
        keyTakeaway = "Interior angle sum of any n-gon is (n - 2) × 180°."
    ),
    QuizQuestion(
        id = "geo_4",
        subject = MathSubject.GEOMETRY,
        difficulty = Difficulty.MEDIUM,
        prompt = "Find the distance between points A(-2, 1) and B(4, 9) in the coordinate plane.",
        options = listOf("10", "14", "8", "√52"),
        correctIndex = 0,
        steps = listOf(
            SolutionStep(1, "Compute coordinate differences", "Δx = 4 - (-2) = 6,  Δy = 9 - 1 = 8", "Find horizontal and vertical run."),
            SolutionStep(2, "Apply distance formula", "d = √(6² + 8²) = √(36 + 64) = √100 = 10", "Distance between A and B is 10 units.")
        ),
        keyTakeaway = "The distance formula is the Pythagorean theorem in coordinate form: √((Δx)² + (Δy)²)."
    ),
    QuizQuestion(
        id = "geo_5",
        subject = MathSubject.GEOMETRY,
        difficulty = Difficulty.HARD,
        prompt = "A cylinder has radius 3 cm and height 10 cm. What is its volume?",
        options = listOf("30π cm³", "90π cm³", "60π cm³", "45π cm³"),
        correctIndex = 1,
        steps = listOf(
            SolutionStep(1, "Recall cylinder volume formula", "V = πr²h", "Multiply base circle area by height."),
            SolutionStep(2, "Substitute r = 3 and h = 10", "V = π(3²)(10) = 90π cm³", "Base area is 9π, times height 10 gives 90π.")
        ),
        keyTakeaway = "Prism and cylinder volumes equal Base Area × Height."
    ),

    // ==================== TRIGONOMETRY ====================
    QuizQuestion(
        id = "trig_1",
        subject = MathSubject.TRIGONOMETRY,
        difficulty = Difficulty.EASY,
        prompt = "What is the exact value of sin(30°) + cos(60°)?",
        options = listOf("1", "√3", "1/2", "√2"),
        correctIndex = 0,
        steps = listOf(
            SolutionStep(1, "Recall special angle values", "sin(30°) = 1/2 and cos(60°) = 1/2", "Complementary angles satisfy sin(θ) = cos(90° - θ)."),
            SolutionStep(2, "Add the values", "1/2 + 1/2 = 1", "The sum equals 1.")
        ),
        keyTakeaway = "Sine and cosine of complementary angles are equal: sin(30°) = cos(60°) = 1/2."
    ),
    QuizQuestion(
        id = "trig_2",
        subject = MathSubject.TRIGONOMETRY,
        difficulty = Difficulty.MEDIUM,
        prompt = "If sin(θ) = 3/5 and θ is in Quadrant I, what is cos(θ)?",
        options = listOf("4/5", "3/4", "5/4", "2/5"),
        correctIndex = 0,
        steps = listOf(
            SolutionStep(1, "Use Pythagorean identity", "sin²(θ) + cos²(θ) = 1", "Substitute sin(θ) = 3/5."),
            SolutionStep(2, "Solve for cos²(θ)", "cos²(θ) = 1 - (3/5)² = 1 - 9/25 = 16/25", "Subtract 9/25 from 1."),
            SolutionStep(3, "Take positive root for Quadrant I", "cos(θ) = +4/5", "Cosine is positive in Quadrant I.")
        ),
        keyTakeaway = "Use sin²θ + cos²θ = 1 and check the quadrant sign."
    ),
    QuizQuestion(
        id = "trig_3",
        subject = MathSubject.TRIGONOMETRY,
        difficulty = Difficulty.MEDIUM,
        prompt = "Convert 5π/6 radians into degrees.",
        options = listOf("120°", "150°", "135°", "210°"),
        correctIndex = 1,
        steps = listOf(
            SolutionStep(1, "Multiply by 180° / π", "(5π/6) × (180° / π)", "The π terms cancel out."),
            SolutionStep(2, "Simplify arithmetic", "5 × (180° / 6) = 5 × 30° = 150°", "5π/6 radians equals 150°.")
        ),
        keyTakeaway = "To convert radians to degrees, multiply by 180°/π."
    ),
    QuizQuestion(
        id = "trig_4",
        subject = MathSubject.TRIGONOMETRY,
        difficulty = Difficulty.MEDIUM,
        prompt = "What is the period of y = 3 sin(2x)?",
        options = listOf("2π", "π", "4π", "π/2"),
        correctIndex = 1,
        steps = listOf(
            SolutionStep(1, "Recall period formula for y = A sin(Bx)", "Period = 2π / |B|", "Here amplitude A = 3 and frequency factor B = 2."),
            SolutionStep(2, "Calculate period", "Period = 2π / 2 = π", "Amplitude affects height, not horizontal period.")
        ),
        keyTakeaway = "For sin(Bx) or cos(Bx), the period is 2π / |B|."
    ),
    QuizQuestion(
        id = "trig_5",
        subject = MathSubject.TRIGONOMETRY,
        difficulty = Difficulty.HARD,
        prompt = "Simplify the expression (1 - cos²θ) / sin(θ) for sin(θ) ≠ 0.",
        options = listOf("cos(θ)", "sin(θ)", "tan(θ)", "sec(θ)"),
        correctIndex = 1,
        steps = listOf(
            SolutionStep(1, "Replace 1 - cos²θ using Pythagorean identity", "1 - cos²θ = sin²θ", "From sin²θ + cos²θ = 1."),
            SolutionStep(2, "Cancel one factor of sin(θ)", "sin²θ / sin(θ) = sin(θ)", "Valid whenever sin(θ) ≠ 0.")
        ),
        keyTakeaway = "Look for 1 - cos²θ = sin²θ and 1 - sin²θ = cos²θ substitutions when simplifying trig fractions."
    )
)
