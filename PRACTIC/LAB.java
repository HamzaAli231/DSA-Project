package PRACTIC;

public class LAB {
    
}




 

Department of Computer Science 
Course Code: CSC201
Course Title: Data Structures and Algorithms
Fall 2026

Lab 06: Analysis of Time and Space Complexities


Objective:
The objective of this experiment is to Generate random list of elements finally Perform Quick and Merge sort on the given array.

                 Student Information

Student Name	SHAHBAZ ULLAH KHAN
Student ID	25fa-007-se
Date	
Assessment 
Marks Obtained	
Remarks	
Signature	




Lab tasks:
Task 1: Analyze Single and Consecutive Loops
Write Java functions to implement the following:
Part A: Single Loop
Implement a function that prints numbers from 1 to n using a single for loop.
Part B: Consecutive Loops
Implement a function containing three separate loops, each executing n times.
Requirements:
1.	Count the total number of iterations performed by each function.
2.	Execute both functions using input sizes 10, 50, 100, 500, and 1000.
3.	Display the total number of iterations.
4.	Identify the time complexity and auxiliary space complexity of both functions.
5.	Compare the number of operations performed by both programs.
Record your results:
Input Size	Single Loop Iterations	Consecutive Loops Total Iterations
10		
50		
100		
500		
1000		

ANS:
PARTA:
CODE:
public class lab5task{
    //task 1 part a:
    public static void singleloop(int n ){
        int count =0;
        for (int i = 1; i <= n; i++){
            System.out.println(i);
            count++;
        }
        System.out.println("Total Iterations: " + count);
    }
    public static void main(String[] args){
        singleloop(10);

    }

}
OUTPUT:
FOR 10:
 
FOR 50:
  
FOR 100:
 
FOR 500:
 
FOR 1000:
 
COMPLEXITY:
TIME COMPLEXITY:0(n)
AUXILARY COMPLEXITY:0(1)

PART B:
CODE:
    public static void consecutiveLoops(int n) {
    int count = 0;
    for (int i = 0; i < n; i++) {
        count++;
    }
    for (int j = 0; j < n; j++) {
        count++;
    }
    for (int k = 0; k < n; k++) {
        count++;
    }
    System.out.println("Total Iterations: " + count);
}
    public static void main(String[] args){
        consecutiveLoops(10);

    }

OUTPUT:
FOR 10:
 
FOR 50:
 
FOR 100:
 
FOR 500:
 
FOR 1000:
 
COMPLEXITY:
TIME COMPLEXITY:
n+n+n=3n
O(n)
AUXILARY COMPLEXITY:
O(1)
PART C:
Input Size	Single Loop Iterations	Three Consecutive Loops
10	10	30
50	50	150
100	100	300
500	500	1500
1000	1000	3000

COMPARISON: The three consecutive loops perform three times as many iterations as the single loop for the same input size. Both have linear time complexity.

Task 2: Analyze Nested Loops
Write three separate Java functions to demonstrate nested loop execution.
Part A: Two Nested Loops
Implement two nested loops where both loops execute n times.
Part B: Three Nested Loops
Implement three nested loops where each loop executes n times.
Part C: Dependent Nested Loops
Implement the following code:
public static void dependentLoops(int n) {

    for (int i = 0; i < n; i++) {

        for (int j = 0; j <= i; j++) {

            System.out.println(i + " " + j);
        }
    }
}
Requirements:
1.	Introduce a counter to count the total number of iterations.
2.	Execute all three functions using n = 5, 10, 20, and 50.
3.	Display the total number of iterations for each function.
4.	Identify the time complexity and auxiliary space complexity.
5.	Compare how the number of operations changes when the input size increases.
Record your results:
Input Size	Two Nested Loops	Three Nested Loops	Dependent Nested Loops
5			
10			
20			
50			


PART A:
CODE:
public static void twoNestedLoops(int n) {
    int count = 0;
    for (int i = 0; i < n; i++) {
        for (int j = 0; j < n; j++) {
            System.out.println(i + " " + j);
            count++;
        }
    }
    System.out.println("Total Iterations: " + count);
}

OUTPUT:
FOR 5:
 
FOR 10:
 
FOR 20:
 
FOR 50:
 
COMPLEXITY:
TIME COMPLEXITY:
n+n(n+1/k)+n(n+1)
O(n2)
AUXILARY COMPLEXITY:
0(1)
PART B:
CODE:
public static void threeNestedLoops(int n) {
    int count = 0;
    for (int i = 0; i < n; i++) {
        for (int j = 0; j < n; j++) {
            for (int k = 0; k < n; k++) {
                System.out.println(i + " " + j + " " + k);
                count++;
            }
        }
    }

OUTPUT:
5:
 
10:
 
20:
 

50:
 

Complexity:
•	Time: O(n³)
•	Auxiliary Space: O(1)

PART C:
CODE:
public static void dependentLoops(int n) {
    int count = 0;
    for (int i = 0; i < n; i++) {
        for (int j = 0; j <= i; j++) {
            System.out.println(i + " " + j);
            count++;
        }
    }
    System.out.println("Total Iterations: " + count);
}
Output:
5:
 
10:
 
20:
 
50:
 
Complexity:
•	Time: O(n²)
•	Auxiliary Space: O(1)
Input Size	Two Nested Loops	Three Nested Loops	Dependent Nested Loops
5	25	125	15
10	100	1000	55
20	400	8000	210
50	2500	125000	1275
Task 3: Analyze While Loops and Logarithmic Complexity
Write two Java functions using while loops.
Part A: Linear While Loop
public static void linearWhile(int n) {

    int i = 1;

    while (i <= n) {

        System.out.println(i);

        i++;
    }
}
Part B: Logarithmic While Loop
public static void logarithmicWhile(int n) {

    int i = 1;

    while (i <= n) {

        System.out.println(i);

        i = i * 2;
    }
}
Requirements:
1.	Count the total number of iterations in both functions.
2.	Execute the programs using n = 10, 100, 1000, and 10000.
3.	Display the values generated by each loop.
4.	Identify the time complexity and auxiliary space complexity.
5.	Explain why multiplying the counter by 2 reduces the number of iterations.
Record your results:
Input Size	Linear While Iterations	Logarithmic While Iterations
10		
100		
1000		
10000		
Part a:
CODE:
public static void linearWhile(int n) {
    int i = 1;
    int count = 0;
    while (i <= n) {
        System.out.println(i);
        count++;
        i++;
    }
    System.out.println("Total Iterations: " + count);
}
OUTPUT:

10:
 
100:
 
1000:
 
10000:
 
Complexity:
•	Time: O(n)
•	Auxiliary Space: O(1)

Part b:
code:
public static void logarithmicWhile(int n) {
    int i = 1;
    int count = 0;
    while (i <= n) {
        System.out.println(i);
        count++;
        i = i * 2;
    }

Output:
10:
 
100:
 
1000:
 
10000:
 
Complexity:
•	Time: O(log n)
•	Auxiliary Space: O(1)
Input Size	Linear While Iterations	Logarithmic While Iterations
10	10	4
100	100	7
1000	1000	10
10000	10000	14
Multiplying the counter by 2 reduces the remaining gap much faster than adding 1. For example, when n = 10000, the linear loop runs 10000 times, while the logarithmic loop runs only 14 times.
	Task 4: Analyze Linearithmic and Exponential Complexity
Implement two Java functions to understand the difference between linearithmic and exponential growth.
Part A: Linearithmic Complexity
Implement the following function:
public static void linearithmic(int n) {

    for (int i = 0; i < n; i++) {

        int j = 1;

        while (j <= n) {

            System.out.println(i + " " + j);

            j = j * 2;
        }
    }
}
Part B: Exponential Complexity
Implement the following recursive function:
public static void exponential(int n) {

    if (n <= 0) {
        return;
    }

    exponential(n - 1);

    exponential(n - 1);
}
Requirements:
1.	Introduce a counter to count the total number of operations or function calls.
2.	Execute the linearithmic function using n = 10, 50, 100, and 500.
3.	Execute the exponential function using n = 1, 2, 3, 4, 5, and 6.
4.	Display the total operations or function calls.
5.	Identify the time complexity and auxiliary space complexity of both functions.
6.	Compare the growth of both programs as the input size increases.
Record your results:
Input Size	Linearithmic Operations	Exponential Function Calls
1		
2		
3		
4		
5		
6		

Part A:
code:
public static void linearithmic(int n) {
    int count = 0;
    for (int i = 0; i < n; i++) {
        int j = 1;
        while (j <= n) {
            System.out.println(i + " " + j);
            count++;
            j = j * 2;
        }
    }

    System.out.println("Total Operations: " + count);
}

Output
10:
 
50:
 
100;
 
500:
 
Complexity:
•	Time: O(n log n)
•	Auxiliary Space: O(1)
Input Size	Linearithmic Operations
10	40
50	300
100	700
500	4500


PART B:
CODE:
public static void exponential(int n) {
    count++;
    if (n <= 0) {
        return;
    }
    exponential(n - 1);
    exponential(n - 1);
}
public static void main(String[] args){
         for (int n = 1; n <= 6; n++) {
        count = 0;
        exponential(n);
        System.out.println(
            "Input: " + n +
            " Total Function Calls: " + count
        );
    }
}
}
Output:
1:
 
2:
 
3:
 
4:
 
5:
 
6:
 
Complexity:
•	Time: O(2ⁿ)
•	Auxiliary Space: O(n)
Input Size	Total Function Calls
1	3
2	7
3	15
4	31
5	63
6	127

Linearithmic operations grow moderately as n increases, whereas the recursive function-call count approximately doubles for every increase of one in n.

Task 5: Analyze Time and Space Complexity of Different Programs
Implement the following three Java functions to understand how memory requirements change with input size.
Part A: Constant Auxiliary Space
public static void constantSpace(int n) {

    int sum = 0;

    for (int i = 1; i <= n; i++) {

        sum = sum + i;
    }

    System.out.println(sum);
}
Part B: Linear Auxiliary Space
public static void linearSpace(int n) {

    int[] arr = new int[n];

    for (int i = 0; i < n; i++) {

        arr[i] = i;
    }

    System.out.println(arr[n - 1]);
}
Part C: Quadratic Auxiliary Space
public static void quadraticSpace(int n) {

    int[][] arr = new int[n][n];

    for (int i = 0; i < n; i++) {

        for (int j = 0; j < n; j++) {

            arr[i][j] = i + j;
        }
    }

    System.out.println(arr[0][0]);
}
Requirements:
1.	Implement all three functions using Java.
2.	Execute the functions using n = 10, 100, and 500.
3.	Observe how the additional memory allocation changes with input size.
4.	Identify the time complexity and auxiliary space complexity of each function.
5.	Explain the difference between constant, linear, and quadratic auxiliary space.
6.	Measure the execution time of each function using System.nanoTime().
7.	Record your observations in the following table.
Function	Input Size	Execution Time (ns)	Time Complexity	Auxiliary Space Complexity
Constant Space	10			
Constant Space	100			
Constant Space	500			
Linear Space	10			
Linear Space	100			
Linear Space	500			
Quadratic Space	10			
Quadratic Space	100			
Quadratic Space	500			
________________________________________


PART A:
CODE:
public static void constantSpace(int n) {
    int sum = 0;
    for (int i = 1; i <= n; i++) {
        sum = sum + i;
    }
    System.out.println(sum);
}
OUTPUT:
10:
 
100:
 
500:
 
Complexity:
•	Time: O(n)
•	Auxiliary Space: O(1)

PART B:
CODE:
public static void linearSpace(int n) {
    int[] arr = new int[n];
    for (int i = 0; i < n; i++) {
        arr[i] = i;
    }
    System.out.println(arr[n - 1]);
}

OUTPUT:
10:
 
100:
 
500:
 
Complexity:
•	Time: O(n)
•	Auxiliary Space: O(n)
PART C:
CODE:
public static void quadraticSpace(int n) {
    int[][] arr = new int[n][n];
    for (int i = 0; i < n; i++) {
        for (int j = 0; j < n; j++) {
            arr[i][j] = i + j;
        }
    }
    System.out.println(arr[0][0]);
}
Complexity:
•	Time: O(n²)
•	Auxiliary Space: O(n²)
TIME IN NANO SECONDS:
CODE:
public static void measureTime(int n) {
    long start, end;
    start = System.nanoTime();
    constantSpace(n);
    end = System.nanoTime();
    long constantTime = end - start;
    start = System.nanoTime();
    linearSpace(n);
    end = System.nanoTime();
    long linearTime = end - start;
    start = System.nanoTime();
    quadraticSpace(n);
    end = System.nanoTime();
    long quadraticTime = end - start;
    System.out.println("Input Size: " + n);
    System.out.println("Constant Space: "
            + constantTime + " ns");
    System.out.println("Linear Space: "
            + linearTime + " ns");
    System.out.println("Quadratic Space: "
            + quadraticTime + " ns");
    System.out.println("Constant Space: "
            + constantTime / 1000000.0 + " ms");
    System.out.println("Linear Space: "
            + linearTime / 1000000.0 + " ms");
    System.out.println("Quadratic Space: "
            + quadraticTime / 1000000.0 + " ms");
}
OUTPUT:
10:
 
100:
 
500:
 
Function	Input Size	Time Complexity	Auxiliary Space Complexity
Constant Space	10	O(n)	O(1)
Constant Space	100	O(n)	O(1)
Constant Space	500	O(n)	O(1)
Linear Space	10	O(n)	O(n)
Linear Space	100	O(n)	O(n)
Linear Space	500	O(n)	O(n)
Quadratic Space	10	O(n²)	O(n²)
Quadratic Space	100	O(n²)	O(n²)
Quadratic Space	500	O(n²)	O(n²)


Add these requirements to Tasks 1–5:
1.	Use System.nanoTime() to measure the execution time of each program.
2.	Test each program with at least three different input sizes.
3.	Record the execution time in nanoseconds and milliseconds.
4.	Compare the execution time with the total number of operations.
5.	Identify whether the observed execution time increases as expected when the input size increases.
6.	
Students must submit:
1.	Complete Java source code for all five tasks.
2.	Screenshots of program execution.
3.	Operation-count tables for different input sizes.
4.	Time and auxiliary space complexity analysis.
5.	Execution-time observations.
6.	A brief conclusion explaining the relationship between input size, runtime, and memory usage.

TASK 1:
Code:
 public static void main(String[] args){
      long start = System.nanoTime();
      singleloop(10);

long end = System.nanoTime();

long executionTime = end - start;

System.out.println("Execution Time: "
        + executionTime + " ns");

System.out.println("Execution Time: "
        + executionTime / 1000000.0 + " ms");
}
}
Output:
 
 
 

CODE:
    public static void main(String[] args){
      long start = System.nanoTime();
      consecutiveLoops(10);

long end = System.nanoTime();

long executionTime = end - start;

System.out.println("Execution Time: "
        + executionTime + " ns");

System.out.println("Execution Time: "
        + executionTime / 1000000.0 + " ms");
}
}
Output:
 
 
 

TASK 2:
CODE:
    public static void main(String[] args){
      long start = System.nanoTime();
      twoNestedLoops(10);

long end = System.nanoTime();

long executionTime = end - start;

System.out.println("Execution Time: "
        + executionTime + " ns");

System.out.println("Execution Time: "
        + executionTime / 1000000.0 + " ms");
}
}
Output:
 
 
 
Codde:
public static void main(String[] args){
      long start = System.nanoTime();
      threeNestedLoops(10);

long end = System.nanoTime();

long executionTime = end - start;

System.out.println("Execution Time: "
        + executionTime + " ns");

System.out.println("Execution Time: "
        + executionTime / 1000000.0 + " ms");
}
}

Output:

 
 
 

Code:
    public static void main(String[] args){
      long start = System.nanoTime();
      dependentLoops(15);

long end = System.nanoTime();

long executionTime = end - start;

System.out.println("Execution Time: "
        + executionTime + " ns");

System.out.println("Execution Time: "
        + executionTime / 1000000.0 + " ms");
}
}

output:
   

task 3:
code:
    public static void main(String[] args){
      long start = System.nanoTime();
      linearWhile(10);

long end = System.nanoTime();

long executionTime = end - start;

System.out.println("Execution Time: "
        + executionTime + " ns");

System.out.println("Execution Time: "
        + executionTime / 1000000.0 + " ms");
}
}

OUTPUT:
 
 
 

CODE:
    public static void main(String[] args){
      long start = System.nanoTime();
      logarithmicWhile(10);

long end = System.nanoTime();

long executionTime = end - start;

System.out.println("Execution Time: "
        + executionTime + " ns");

System.out.println("Execution Time: "
        + executionTime / 1000000.0 + " ms");
}
}

Output:
   

Task4:
code:
    public static void main(String[] args){
      long start = System.nanoTime();
      linearithmic(10);

long end = System.nanoTime();

long executionTime = end - start;

System.out.println("Execution Time: "
        + executionTime + " ns");

System.out.println("Execution Time: "
        + executionTime / 1000000.0 + " ms");
}
}
Output:
 
  
Code:
    public static void main(String[] args){
      long start = System.nanoTime();
      exponential(20);

long end = System.nanoTime();

long executionTime = end - start;

System.out.println("Execution Time: "
        + executionTime + " ns");

System.out.println("Execution Time: "
        + executionTime / 1000000.0 + " ms");
}
}

Output:
 
  
TASK 5:
CODE:
    public static void main(String[] args){
      long start = System.nanoTime();
      constantSpace(1000);

long end = System.nanoTime();

long executionTime = end - start;

System.out.println("Execution Time: "
        + executionTime + " ns");

System.out.println("Execution Time: "
        + executionTime / 1000000.0 + " ms");
}
}
Output:
 
  
Code:
    public static void main(String[] args){
      long start = System.nanoTime();
    linearSpace(100);

long end = System.nanoTime();

long executionTime = end - start;

System.out.println("Execution Time: "
        + executionTime + " ns");

System.out.println("Execution Time: "
        + executionTime / 1000000.0 + " ms");
}
}

OUTPUT:
 
  
Code:
    public static void main(String[] args){
      long start = System.nanoTime();
  quadraticSpace(1000);

long end = System.nanoTime();

long executionTime = end - start;

System.out.println("Execution Time: "
        + executionTime + " ns");

System.out.println("Execution Time: "
        + executionTime / 1000000.0 + " ms");
}
}
Output:
 
 
 

















