package com.example.data.curriculum

internal val offlineFormulas: List<FormulaEntry> = listOf(
    // ARITHMETIC
    FormulaEntry("f_arith_1", MathSubject.ARITHMETIC, "Percent Change", "%Δ = ((New - Old) / Old) × 100%", "Positive = increase, Negative = decrease", "Measuring growth, discounts, or error margins.", "From 40 to 50: ((50 - 40)/40) × 100% = +25%"),
    FormulaEntry("f_arith_2", MathSubject.ARITHMETIC, "Compound Interest", "A = P(1 + r/n)^(nt)", "P: principal, r: annual rate, n: compounds/yr, t: years", "Calculating savings growth or loan balances.", "$1000 at 6% monthly for 2 yrs: 1000(1.005)²⁴ ≈ $1127.16"),
    FormulaEntry("f_arith_3", MathSubject.ARITHMETIC, "GCD & LCM Identity", "GCD(a, b) × LCM(a, b) = a × b", "Valid for any two positive integers a, b", "Quickly finding LCM once GCD is known.", "GCD(12, 18)=6 ⇒ LCM = (12×18)/6 = 36"),
    FormulaEntry("f_arith_4", MathSubject.ARITHMETIC, "Arithmetic Series Sum", "Sₙ = (n / 2)(a₁ + aₙ)", "n: terms, a₁: first term, aₙ: nth term", "Summing equally spaced sequences fast.", "1 + 2 + ... + 100 = (100/2)(1 + 100) = 5050"),
    FormulaEntry("f_arith_5", MathSubject.ARITHMETIC, "Geometric Series Sum", "Sₙ = a₁(1 - rⁿ) / (1 - r)", "r ≠ 1 common ratio, n terms", "Summing exponential growth sequences.", "1 + 2 + 4 + 8 = 1(1 - 2⁴)/(1 - 2) = 15"),

    // ALGEBRA
    FormulaEntry("f_alg_1", MathSubject.ALGEBRA, "Quadratic Formula", "x = (-b ± √(b² - 4ac)) / (2a)", "For ax² + bx + c = 0 with a ≠ 0", "Solving any quadratic equation regardless of factorability.", "x² - 5x + 6 = 0 ⇒ (5 ± √(25-24))/2 = 3, 2"),
    FormulaEntry("f_alg_2", MathSubject.ALGEBRA, "Difference of Squares", "a² - b² = (a - b)(a + b)", "Any expressions a, b", "Factoring binomials and rationalizing limits.", "x² - 49 = (x - 7)(x + 7)"),
    FormulaEntry("f_alg_3", MathSubject.ALGEBRA, "Logarithm Change of Base", "log_b(x) = ln(x) / ln(b)", "b > 0, b ≠ 1, x > 0", "Evaluating non-base-10 logs on a calculator.", "log₂(10) = ln(10)/ln(2) ≈ 3.3219"),
    FormulaEntry("f_alg_4", MathSubject.ALGEBRA, "Vertex of a Parabola", "h = -b / (2a),  k = f(h)", "For f(x) = ax² + bx + c", "Finding minimum or maximum value of a quadratic.", "y = x² - 6x + 5 ⇒ vertex at x = 3, y = -4"),
    FormulaEntry("f_alg_5", MathSubject.ALGEBRA, "Exponent Quotient Rule", "aᵐ / aⁿ = a^(m - n)", "a ≠ 0", "Simplifying algebraic powers and scientific notation.", "x⁵ / x² = x³"),
    FormulaEntry("f_alg_6", MathSubject.ALGEBRA, "Binomial Square", "(a ± b)² = a² ± 2ab + b²", "Preserve middle 2ab term!", "Expanding quadratics and completing the square.", "(x + 3)² = x² + 6x + 9"),

    // GEOMETRY
    FormulaEntry("f_geo_1", MathSubject.GEOMETRY, "Pythagorean Theorem", "a² + b² = c²", "a, b: legs; c: hypotenuse", "Finding missing side of any right triangle.", "5² + 12² = 169 ⇒ c = 13"),
    FormulaEntry("f_geo_2", MathSubject.GEOMETRY, "Circle Area & Circumference", "A = πr²,   C = 2πr", "r: radius", "2D circular measurements.", "r = 4 ⇒ A = 16π, C = 8π"),
    FormulaEntry("f_geo_3", MathSubject.GEOMETRY, "Sphere Volume & Surface", "V = (4/3)πr³,   SA = 4πr²", "r: sphere radius", "3D spherical geometry problems.", "r = 3 ⇒ V = 36π, SA = 36π"),
    FormulaEntry("f_geo_4", MathSubject.GEOMETRY, "Cone Volume", "V = (1/3)πr²h", "r: base radius, h: perpendicular height", "Finding capacity of conical shapes.", "r = 3, h = 4 ⇒ V = 12π"),
    FormulaEntry("f_geo_5", MathSubject.GEOMETRY, "Heron's Triangle Area", "A = √(s(s - a)(s - b)(s - c))", "s = (a + b + c)/2 semiperimeter", "Triangle area when only 3 side lengths are known.", "Sides 3,4,5: s=6 ⇒ √(6·3·2·1) = 6"),
    FormulaEntry("f_geo_6", MathSubject.GEOMETRY, "Polygon Interior Sum", "S = (n - 2) × 180°", "n: number of sides", "Finding missing angles in any polygon.", "Hexagon (n=6): 4 × 180° = 720°"),

    // TRIGONOMETRY
    FormulaEntry("f_trig_1", MathSubject.TRIGONOMETRY, "Pythagorean Trig Identity", "sin²θ + cos²θ = 1", "Holds for all real angles θ", "Converting between sine and cosine.", "sinθ = 5/13 ⇒ cosθ = ±12/13"),
    FormulaEntry("f_trig_2", MathSubject.TRIGONOMETRY, "Law of Sines", "a / sin(A) = b / sin(B) = c / sin(C)", "Sides opposite angles A, B, C", "Solving AAS, ASA, or SSA triangles.", "a=10, A=30°, B=45° ⇒ b = 10·sin45°/sin30° = 10√2"),
    FormulaEntry("f_trig_3", MathSubject.TRIGONOMETRY, "Law of Cosines", "c² = a² + b² - 2ab cos(C)", "Angle C is between sides a and b", "Solving SAS or SSS triangles.", "a=3, b=4, C=90° ⇒ c² = 25 ⇒ c = 5"),
    FormulaEntry("f_trig_4", MathSubject.TRIGONOMETRY, "Double Angle for Sine", "sin(2θ) = 2 sin(θ) cos(θ)", "All real angles θ", "Simplifying equations and calculus integrals.", "sin(60°) = 2 sin(30°) cos(30°) = √3/2"),
    FormulaEntry("f_trig_5", MathSubject.TRIGONOMETRY, "Double Angle for Cosine", "cos(2θ) = cos²θ - sin²θ = 1 - 2sin²θ", "All real angles θ", "Trig proofs and power-reduction.", "cos(2·45°) = cos²45° - sin²45° = 0"),

    // CALCULUS
    FormulaEntry("f_calc_1", MathSubject.CALCULUS, "Power Rule (Derivative)", "d/dx [xⁿ] = n · xⁿ⁻¹", "Any real exponent n ≠ 0", "Differentiating polynomials and roots.", "d/dx(√x) = d/dx(x^½) = 1 / (2√x)"),
    FormulaEntry("f_calc_2", MathSubject.CALCULUS, "Product Rule", "(fg)' = f'g + fg'", "Differentiable functions f, g", "Differentiating products of two functions.", "d/dx(x·eˣ) = 1·eˣ + x·eˣ = eˣ(1 + x)"),
    FormulaEntry("f_calc_3", MathSubject.CALCULUS, "Quotient Rule", "(f/g)' = (f'g - fg') / g²", "g(x) ≠ 0", "Differentiating rational expressions.", "d/dx(x/(x+1)) = ((x+1) - x)/(x+1)² = 1/(x+1)²"),
    FormulaEntry("f_calc_4", MathSubject.CALCULUS, "Chain Rule", "d/dx [f(g(x))] = f'(g(x)) · g'(x)", "Composite differentiable functions", "Differentiating nested functions.", "d/dx(e^(3x)) = 3e^(3x)"),
    FormulaEntry("f_calc_5", MathSubject.CALCULUS, "Integration Power Rule", "∫ xⁿ dx = xⁿ⁺¹ / (n + 1) + C", "n ≠ -1", "Antiderivatives of power terms.", "∫ x³ dx = x⁴ / 4 + C"),
    FormulaEntry("f_calc_6", MathSubject.CALCULUS, "Integration by Parts", "∫ u dv = uv - ∫ v du", "Choose u via LIATE priority", "Integrating products like x·sin(x) or ln(x).", "∫ x·eˣ dx = x·eˣ - eˣ + C"),

    // STATISTICS & PROBABILITY
    FormulaEntry("f_stat_1", MathSubject.STATISTICS, "Sample Standard Deviation", "s = √( Σ(xᵢ - x̄)² / (n - 1) )", "x̄: sample mean, n: sample size", "Measuring spread from sample data.", "For {2,4,6}: x̄=4, s = √(8/2) = 2"),
    FormulaEntry("f_stat_2", MathSubject.STATISTICS, "Combinations (nCr)", "C(n, k) = n! / (k!(n - k)!)", "Order does not matter", "Selecting subsets, lottery, committees.", "C(6, 2) = (6×5)/2 = 15"),
    FormulaEntry("f_stat_3", MathSubject.STATISTICS, "Permutations (nPr)", "P(n, k) = n! / (n - k)!", "Order matters", "Rankings, codes, seating arrangements.", "P(5, 2) = 5 × 4 = 20"),
    FormulaEntry("f_stat_4", MathSubject.STATISTICS, "Bayes' Theorem", "P(A|B) = P(B|A)·P(A) / P(B)", "P(B) > 0", "Updating beliefs given new evidence.", "Used in medical testing & spam filtering."),
    FormulaEntry("f_stat_5", MathSubject.STATISTICS, "Z-Score Standardization", "z = (x - μ) / σ", "μ: mean, σ: standard deviation", "Comparing scores across different normal scales.", "Score 85 with μ=75, σ=5 ⇒ z = +2.0"),

    // LINEAR ALGEBRA
    FormulaEntry("f_lin_1", MathSubject.LINEAR_ALGEBRA, "2×2 Matrix Determinant", "det([[a,b],[c,d]]) = ad - bc", "Square 2×2 matrix", "Checking invertibility and area scaling.", "det([[2,3],[1,4]]) = 8 - 3 = 5"),
    FormulaEntry("f_lin_2", MathSubject.LINEAR_ALGEBRA, "2×2 Matrix Inverse", "A⁻¹ = (1/det(A)) · [[d, -b], [-c, a]]", "Requires det(A) ≠ 0", "Solving 2×2 linear systems Ax = b.", "Inverse of [[1,2],[3,4]] is -½[[4,-2],[-3,1]]"),
    FormulaEntry("f_lin_3", MathSubject.LINEAR_ALGEBRA, "Vector Dot Product", "u · v = Σ uᵢvᵢ = ||u|| ||v|| cos(θ)", "θ: angle between u and v", "Testing orthogonality and computing projections.", "(1,2)·(3,4) = 3 + 8 = 11"),
    FormulaEntry("f_lin_4", MathSubject.LINEAR_ALGEBRA, "3D Vector Cross Product", "||u × v|| = ||u|| ||v|| sin(θ)", "Perpendicular to both u and v", "Finding surface normals and parallelogram area.", "i × j = k"),
    FormulaEntry("f_lin_5", MathSubject.LINEAR_ALGEBRA, "Eigenvalue Equation", "A·v = λ·v   ⇔   det(A - λI) = 0", "v ≠ 0 eigenvector, λ eigenvalue", "Stability analysis, PCA, differential systems.", "Scaling directions invariant under transform A.")
)
