package com.example.data.curriculum

internal val quizzesPart2: List<QuizQuestion> = listOf(
    // ==================== CALCULUS ====================
    QuizQuestion(
        id = "calc_1",
        subject = MathSubject.CALCULUS,
        difficulty = Difficulty.EASY,
        prompt = "Find the derivative f'(x) of f(x) = 4x³ - 5x + 9.",
        options = listOf("12x² - 5", "12x² - 5x", "4x² - 5", "12x³ - 5"),
        correctIndex = 0,
        steps = listOf(
            SolutionStep(1, "Apply the Power Rule to each term", "d/dx(4x³) = 4·3x² = 12x²", "Bring exponent down and reduce exponent by 1."),
            SolutionStep(2, "Differentiate linear and constant terms", "d/dx(-5x) = -5,  d/dx(9) = 0", "Constants have zero rate of change."),
            SolutionStep(3, "Combine results", "f'(x) = 12x² - 5", "Derivative is 12x² - 5.")
        ),
        keyTakeaway = "Power rule: d/dx(axⁿ) = a·n·xⁿ⁻¹, and the derivative of any constant is 0."
    ),
    QuizQuestion(
        id = "calc_2",
        subject = MathSubject.CALCULUS,
        difficulty = Difficulty.MEDIUM,
        prompt = "Evaluate the limit: lim(x→2) (x² - 4) / (x - 2)",
        options = listOf("0", "2", "4", "Undefined"),
        correctIndex = 2,
        steps = listOf(
            SolutionStep(1, "Notice 0/0 indeterminate form at x = 2", "(2² - 4)/(2 - 2) = 0/0", "Direct substitution is indeterminate, so factor first."),
            SolutionStep(2, "Factor numerator as difference of squares", "(x - 2)(x + 2) / (x - 2) = x + 2  (for x ≠ 2)", "Cancel common factor (x - 2)."),
            SolutionStep(3, "Evaluate limit as x → 2", "2 + 2 = 4", "The limit is 4.")
        ),
        keyTakeaway = "When a limit yields 0/0, factor and cancel or rationalize before substituting."
    ),
    QuizQuestion(
        id = "calc_3",
        subject = MathSubject.CALCULUS,
        difficulty = Difficulty.MEDIUM,
        prompt = "Evaluate the definite integral: ∫₀² 3x² dx",
        options = listOf("6", "8", "12", "4"),
        correctIndex = 1,
        steps = listOf(
            SolutionStep(1, "Find antiderivative of 3x²", "F(x) = x³", "Since d/dx(x³) = 3x²."),
            SolutionStep(2, "Apply Fundamental Theorem of Calculus", "F(2) - F(0) = 2³ - 0³ = 8 - 0 = 8", "Evaluate antiderivative at upper minus lower bound.")
        ),
        keyTakeaway = "For ∫ₐᵇ f(x)dx, compute F(b) - F(a) where F'(x) = f(x)."
    ),
    QuizQuestion(
        id = "calc_4",
        subject = MathSubject.CALCULUS,
        difficulty = Difficulty.HARD,
        prompt = "Differentiate y = sin(3x²)",
        options = listOf("cos(3x²)", "6x cos(3x²)", "3x cos(3x²)", "-6x cos(3x²)"),
        correctIndex = 1,
        steps = listOf(
            SolutionStep(1, "Identify outer and inner functions for Chain Rule", "Outer: sin(u), Inner: u = 3x²", "Chain Rule: dy/dx = (dy/du)·(du/dx)."),
            SolutionStep(2, "Differentiate outer and multiply by inner derivative", "cos(3x²) · (6x) = 6x cos(3x²)", "Derivative of 3x² is 6x.")
        ),
        keyTakeaway = "Chain rule: differentiate the outside leaving the inside intact, then multiply by the derivative of the inside."
    ),
    QuizQuestion(
        id = "calc_5",
        subject = MathSubject.CALCULUS,
        difficulty = Difficulty.HARD,
        prompt = "At what x-value does f(x) = x³ - 3x have a local minimum?",
        options = listOf("x = -1", "x = 0", "x = 1", "x = 3"),
        correctIndex = 2,
        steps = listOf(
            SolutionStep(1, "Find critical points where f'(x) = 0", "f'(x) = 3x² - 3 = 0  ⇒  x = ±1", "Solve 3(x² - 1) = 0."),
            SolutionStep(2, "Use Second Derivative Test", "f''(x) = 6x", "At x = 1, f''(1) = 6 > 0 (concave up ⇒ local minimum). At x = -1, f''(-1) = -6 < 0 (local maximum).")
        ),
        keyTakeaway = "A critical point with f'(c) = 0 and f''(c) > 0 is a local minimum."
    ),

    // ==================== STATISTICS & PROBABILITY ====================
    QuizQuestion(
        id = "stat_1",
        subject = MathSubject.STATISTICS,
        difficulty = Difficulty.EASY,
        prompt = "Find the median of the dataset: {14, 7, 22, 9, 18, 11}",
        options = listOf("12.5", "13.5", "11", "14"),
        correctIndex = 0,
        steps = listOf(
            SolutionStep(1, "Sort the numbers in ascending order", "{7, 9, 11, 14, 18, 22}", "Always sort data before finding the median."),
            SolutionStep(2, "Average the two middle values", "(11 + 14) / 2 = 25 / 2 = 12.5", "With 6 items (even), the median is the mean of the 3rd and 4th items.")
        ),
        keyTakeaway = "Sort first; for an even number of observations, average the two center values."
    ),
    QuizQuestion(
        id = "stat_2",
        subject = MathSubject.STATISTICS,
        difficulty = Difficulty.MEDIUM,
        prompt = "A fair 6-sided die is rolled twice. What is the probability that the sum is 7?",
        options = listOf("1/6", "1/12", "5/36", "7/36"),
        correctIndex = 0,
        steps = listOf(
            SolutionStep(1, "Count total possible outcomes", "6 × 6 = 36", "Each die has 6 equally likely faces."),
            SolutionStep(2, "List pairs summing to 7", "(1,6), (2,5), (3,4), (4,3), (5,2), (6,1) → 6 outcomes", "There are 6 favorable ordered pairs."),
            SolutionStep(3, "Compute probability", "6 / 36 = 1/6", "Reduce the fraction to lowest terms.")
        ),
        keyTakeaway = "Probability = Favorable Outcomes / Total Outcomes in a uniform sample space."
    ),
    QuizQuestion(
        id = "stat_3",
        subject = MathSubject.STATISTICS,
        difficulty = Difficulty.MEDIUM,
        prompt = "In how many ways can a 3-person committee be chosen from 7 students?",
        options = listOf("210", "35", "21", "42"),
        correctIndex = 1,
        steps = listOf(
            SolutionStep(1, "Use combinations (order does not matter)", "C(7, 3) = 7! / (3! · 4!)", "Committees have no rank order, so use nCr."),
            SolutionStep(2, "Simplify factorials", "(7 × 6 × 5) / (3 × 2 × 1) = 210 / 6 = 35", "There are 35 unique 3-person committees.")
        ),
        keyTakeaway = "Use combinations C(n, k) when selection order does not matter."
    ),
    QuizQuestion(
        id = "stat_4",
        subject = MathSubject.STATISTICS,
        difficulty = Difficulty.MEDIUM,
        prompt = "What is the population standard deviation of {2, 4, 6, 8}?",
        options = listOf("√5", "5", "2", "√10"),
        correctIndex = 0,
        steps = listOf(
            SolutionStep(1, "Compute the mean μ", "μ = (2 + 4 + 6 + 8) / 4 = 20 / 4 = 5", "Find the arithmetic average."),
            SolutionStep(2, "Find squared deviations from 5", "(-3)² + (-1)² + 1² + 3² = 9 + 1 + 1 + 9 = 20", "Square each difference (xᵢ - μ)."),
            SolutionStep(3, "Divide by N = 4 and take square root", "σ = √(20 / 4) = √5", "Variance is 5, so standard deviation is √5.")
        ),
        keyTakeaway = "Standard deviation is the square root of the average squared deviation from the mean."
    ),
    QuizQuestion(
        id = "stat_5",
        subject = MathSubject.STATISTICS,
        difficulty = Difficulty.HARD,
        prompt = "In a normal distribution, approximately what percentage of data falls within ±2 standard deviations of the mean?",
        options = listOf("68%", "95%", "99.7%", "75%"),
        correctIndex = 1,
        steps = listOf(
            SolutionStep(1, "Recall the Empirical (68–95–99.7) Rule", "±1σ ≈ 68%, ±2σ ≈ 95%, ±3σ ≈ 99.7%", "Standard property of bell-shaped normal curves."),
            SolutionStep(2, "Match ±2σ", "≈ 95%", "About 95% of observations lie within 2 standard deviations.")
        ),
        keyTakeaway = "Remember 68–95–99.7 for 1, 2, and 3 standard deviations in normal distributions."
    ),

    // ==================== LINEAR ALGEBRA ====================
    QuizQuestion(
        id = "lin_1",
        subject = MathSubject.LINEAR_ALGEBRA,
        difficulty = Difficulty.EASY,
        prompt = "Compute the dot product of vectors u = (3, -2, 4) and v = (1, 5, -1).",
        options = listOf("-11", "-7", "9", "-15"),
        correctIndex = 0,
        steps = listOf(
            SolutionStep(1, "Multiply corresponding components", "3(1) + (-2)(5) + 4(-1)", "Dot product multiplies componentwise and sums."),
            SolutionStep(2, "Sum the products", "3 - 10 - 4 = -11", "The dot product is the scalar -11.")
        ),
        keyTakeaway = "u · v = u₁v₁ + u₂v₂ + u₃v₃ produces a scalar."
    ),
    QuizQuestion(
        id = "lin_2",
        subject = MathSubject.LINEAR_ALGEBRA,
        difficulty = Difficulty.MEDIUM,
        prompt = "What is the determinant of the 2×2 matrix [[4, 3], [2, 5]]?",
        options = listOf("14", "26", "10", "-14"),
        correctIndex = 0,
        steps = listOf(
            SolutionStep(1, "Apply 2×2 determinant formula ad - bc", "det = (4)(5) - (3)(2)", "Multiply main diagonal minus anti-diagonal."),
            SolutionStep(2, "Evaluate", "20 - 6 = 14", "Since det ≠ 0, the matrix is invertible.")
        ),
        keyTakeaway = "For [[a, b], [c, d]], det = ad - bc."
    ),
    QuizQuestion(
        id = "lin_3",
        subject = MathSubject.LINEAR_ALGEBRA,
        difficulty = Difficulty.MEDIUM,
        prompt = "What is the magnitude ||v|| of the vector v = (6, -8)?",
        options = listOf("10", "14", "2", "√14"),
        correctIndex = 0,
        steps = listOf(
            SolutionStep(1, "Square each component and sum", "6² + (-8)² = 36 + 64 = 100", "Euclidean norm extends Pythagoras."),
            SolutionStep(2, "Take square root", "||v|| = √100 = 10", "Vector length is 10.")
        ),
        keyTakeaway = "||v|| = √(v₁² + v₂² + ...)."
    ),
    QuizQuestion(
        id = "lin_4",
        subject = MathSubject.LINEAR_ALGEBRA,
        difficulty = Difficulty.HARD,
        prompt = "Two nonzero vectors u and v are orthogonal if and only if:",
        options = listOf("u · v = 1", "u · v = 0", "||u|| = ||v||", "u × v = 0"),
        correctIndex = 1,
        steps = listOf(
            SolutionStep(1, "Examine geometric dot product formula", "u · v = ||u|| ||v|| cos(θ)", "θ is the angle between the two vectors."),
            SolutionStep(2, "Set θ = 90° (orthogonal)", "cos(90°) = 0  ⇒  u · v = 0", "Zero dot product guarantees perpendicularity.")
        ),
        keyTakeaway = "Orthogonal (perpendicular) vectors always have a dot product equal to 0."
    ),
    QuizQuestion(
        id = "lin_5",
        subject = MathSubject.LINEAR_ALGEBRA,
        difficulty = Difficulty.HARD,
        prompt = "What is the trace of matrix A = [[3, -1, 4], [0, 7, 2], [5, 1, -2]]?",
        options = listOf("8", "12", "19", "6"),
        correctIndex = 0,
        steps = listOf(
            SolutionStep(1, "Identify main diagonal entries", "a₁₁ = 3, a₂₂ = 7, a₃₃ = -2", "The trace sums entries from top-left to bottom-right."),
            SolutionStep(2, "Sum diagonal entries", "tr(A) = 3 + 7 + (-2) = 8", "Trace equals the sum of eigenvalues.")
        ),
        keyTakeaway = "The trace of a square matrix is the sum of its main diagonal entries."
    )
)

internal val offlineWalkthroughs: List<TopicWalkthrough> = listOf(
    TopicWalkthrough(
        id = "wt_arith_1",
        subject = MathSubject.ARITHMETIC,
        title = "Euclidean Algorithm for GCD",
        problemStatement = "Find GCD(252, 105) step by step without factoring.",
        difficulty = Difficulty.MEDIUM,
        steps = listOf(
            SolutionStep(1, "Divide larger by smaller", "252 = 2 × 105 + 42", "Remainder is 42."),
            SolutionStep(2, "Shift divisor and remainder", "105 = 2 × 42 + 21", "Replace 252 with 105 and 105 with 42."),
            SolutionStep(3, "Repeat until remainder is 0", "42 = 2 × 21 + 0", "Last nonzero remainder is 21, so GCD(252, 105) = 21.")
        ),
        summaryTip = "The Euclidean Algorithm works in logarithmic time even for huge integers."
    ),
    TopicWalkthrough(
        id = "wt_alg_1",
        subject = MathSubject.ALGEBRA,
        title = "Completing the Square",
        problemStatement = "Solve 2x² + 8x - 10 = 0 by completing the square.",
        difficulty = Difficulty.MEDIUM,
        steps = listOf(
            SolutionStep(1, "Divide by leading coefficient 2", "x² + 4x - 5 = 0  ⇒  x² + 4x = 5", "Move the constant term to the right side."),
            SolutionStep(2, "Add (b/2)² to both sides", "x² + 4x + 4 = 5 + 4  ⇒  (x + 2)² = 9", "Half of 4 is 2, and 2² = 4."),
            SolutionStep(3, "Take square root and isolate x", "x + 2 = ±3  ⇒  x = 1 or x = -5", "Check both solutions in the original equation.")
        ),
        summaryTip = "Completing the square also converts quadratics into vertex form a(x - h)² + k."
    ),
    TopicWalkthrough(
        id = "wt_geo_1",
        subject = MathSubject.GEOMETRY,
        title = "Sector Area & Arc Length",
        problemStatement = "A circle of radius 12 cm has a 60° central angle. Find its arc length and sector area.",
        difficulty = Difficulty.EASY,
        steps = listOf(
            SolutionStep(1, "Find fraction of full circle", "60° / 360° = 1/6", "A 60° sector is one-sixth of the whole circle."),
            SolutionStep(2, "Compute arc length", "L = (1/6) × 2π(12) = 4π cm", "Multiply fraction by circumference 2πr."),
            SolutionStep(3, "Compute sector area", "A = (1/6) × π(12²) = 24π cm²", "Multiply fraction by total area πr².")
        ),
        summaryTip = "Both arc length and sector area scale linearly with the central angle ratio θ/360°."
    ),
    TopicWalkthrough(
        id = "wt_trig_1",
        subject = MathSubject.TRIGONOMETRY,
        title = "Law of Cosines Triangle Solve",
        problemStatement = "In triangle ABC, side a = 5, b = 7, and included angle C = 60°. Find side c.",
        difficulty = Difficulty.MEDIUM,
        steps = listOf(
            SolutionStep(1, "Write Law of Cosines", "c² = a² + b² - 2ab cos(C)", "Use when given two sides and the included angle (SAS)."),
            SolutionStep(2, "Substitute values", "c² = 5² + 7² - 2(5)(7)cos(60°)", "cos(60°) = 1/2."),
            SolutionStep(3, "Simplify and take root", "c² = 25 + 49 - 35 = 39  ⇒  c = √39 ≈ 6.24", "Side c is √39 units.")
        ),
        summaryTip = "Law of Cosines generalizes the Pythagorean theorem to non-right triangles."
    ),
    TopicWalkthrough(
        id = "wt_calc_1",
        subject = MathSubject.CALCULUS,
        title = "Integration by u-Substitution",
        problemStatement = "Evaluate ∫ 2x · cos(x²) dx.",
        difficulty = Difficulty.MEDIUM,
        steps = listOf(
            SolutionStep(1, "Choose substitution u", "Let u = x²", "Notice its derivative 2x appears outside the cosine."),
            SolutionStep(2, "Compute differential du", "du = 2x dx", "Rewrite integral purely in terms of u."),
            SolutionStep(3, "Integrate and substitute back", "∫ cos(u) du = sin(u) + C = sin(x²) + C", "Always restore the original variable x for indefinite integrals.")
        ),
        summaryTip = "Look for an inner function whose derivative (up to a constant factor) multiplies the integrand."
    ),
    TopicWalkthrough(
        id = "wt_stat_1",
        subject = MathSubject.STATISTICS,
        title = "Bayes' Theorem Diagnostic Test",
        problemStatement = "1% of a population has a condition. A test is 95% sensitive and has a 5% false positive rate. Find P(Condition | Positive).",
        difficulty = Difficulty.HARD,
        steps = listOf(
            SolutionStep(1, "Compute total probability of a positive test", "P(+) = (0.01)(0.95) + (0.99)(0.05) = 0.0095 + 0.0495 = 0.059", "Add true positives and false positives."),
            SolutionStep(2, "Apply Bayes' Theorem", "P(C | +) = 0.0095 / 0.059 ≈ 0.161 (16.1%)", "True positives divided by all positive tests.")
        ),
        summaryTip = "Base rates strongly influence posterior probabilities when the condition is rare."
    ),
    TopicWalkthrough(
        id = "wt_lin_1",
        subject = MathSubject.LINEAR_ALGEBRA,
        title = "Finding Eigenvalues of a 2×2 Matrix",
        problemStatement = "Find the eigenvalues of A = [[2, 1], [1, 2]].",
        difficulty = Difficulty.HARD,
        steps = listOf(
            SolutionStep(1, "Set up characteristic equation det(A - λI) = 0", "det([[2-λ, 1], [1, 2-λ]]) = 0", "Subtract λ along the main diagonal."),
            SolutionStep(2, "Expand determinant", "(2 - λ)² - 1 = 0  ⇒  (2 - λ)² = 1", "Take square root: 2 - λ = ±1."),
            SolutionStep(3, "Solve for eigenvalues", "λ₁ = 3,  λ₂ = 1", "Verify: tr(A) = 2 + 2 = 4 = 3 + 1 and det(A) = 3 = 3 × 1.")
        ),
        summaryTip = "For any 2×2 matrix, eigenvalues always sum to the trace and multiply to the determinant."
    )
)
