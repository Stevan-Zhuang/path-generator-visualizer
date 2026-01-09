# Group2Project2: Path Generator & Visualizer

A tool that:

- Generates execution paths for a given method.
- Finds method inputs that trigger each satisfiable path.
- Visualizes each satisfiable path.

Our tool is for developers with a broad range of experience levels, from beginners to experts. For example:

- New programmers can use the tool to visually understand test cases as they grasp the concept of testing.
- Programmers with more experience can use the tool to speed-up development by automatically generating test cases, ensuring that the code is well tested over all the different cases.

[Group 2 Project 2 Video Showcase](https://drive.google.com/file/d/1OFcmCnrcRVijQw0-XfbNVwX3-7ior578/view?usp=sharing)

## Project criteria

Our project addresses the static analysis (first) and visualization (third) criteria from the project requirements.

We focus on static analysis because we are interested in capturing all possible execution paths within the code.
Unlike dynamic analysis, which is limited to the paths encountered during runtime, static analysis ensures that we explore every potential path, providing a more comprehensive view of the code’s behavior.
We are interested in all paths as it is critical to achieve full code coverage.

In terms of visualization, we generate control flow diagrams that represent individual execution paths.
We found it more effective to express each path as its own diagram, rather than attempting to represent all paths within a single, potentially complex image.
This approach allows users to clearly see and understand each specific execution flow, making it easier to analyze and test the method.
This approach enhances the clarity and utility of the tool, providing users with a more manageable and insightful way to interpret the execution paths in their code.

## Frameworks used

We used Maven to manage our dependencies.
Specifically, we used these libraries:

- Java Parser, to parse Java source code.
- Z3, to generate a solution for an execution path.
- Junit, for testing.
- Apache commons, to interact with the file system, e.g., create directories and files.
- Graphviz, to create a PNG image from a Dot text file.

NOTE: Check the `pom.xml` file for exact versions.

## How to run

- Go to `out/artifacts/Group2Project2_jar` directory.

```shell
cd out/artifacts/Group2Project2_jar
```

> [!IMPORTANT]
> Make sure the `run.sh` file has LF line endings.

```shell
# should NOT say the file has "CRLF line terminators"
file run.sh
```

- Run the project with `run.sh` script, giving it
    - (1) The Java file with methods.
    - (2) The name of the method to analyze.

Example:

```shell
bash run.sh SampleCode.java simpleSwitch
```

The output is generated in the form of

- Raw Dot files, stored under `dot-text-files` directory.
- PNG images, stored under `dot-images` directory.

```shell
ls dot-text-files/ dot-images/
```

NOTE: Each text-image file pair represents a satisfiable execution path.

## Sample methods

We provide the `SampleCode.java` file with sample methods for testing.

However, you are free to modify an existing method there or add a new one, as long as the resulting method is within the constraints of our tool.

## Supported types & operations

- Integers
  * `+`
  * `-`
  * `*`
    * Factorization is a hard problem, so the solver is unstable with large numbers.
  * `++`
    * Supporting both postfix and prefix.
  * `--`
    * Supporting both postfix and prefix.

- Booleans
  * `&&`
  * `||`
  * `!`

- Strings, with the following String methods
  * `string.length()`
  * `string.charAt(index)`
  * `string.substring(beginIndex)`
  * `string.substring(beginIndex, endIndex)`
  * `string.contains(s)`
  * `string.startsWith(prefix)`
  * `string.endsWith(suffix)`
  * `string1.equals(string2)`

## Supported control flow structures

- Control flow keywords
  * `return`
  * `continue`
  * `break`
    * Including the handling in switches.

- If-statements, with the following comparison operators
  * `==`
  * `!=`
  * `<`
  * `>`
  * `<=`
  * `>=`

- Switch-statements
  * Including case fall-through.
  * Including Java switch syntax with `->`

- For loops
  * Including complex for-loops with multiple variables in initialization and update.

- While loops.

## Limitations

Our tool has the following limitations:

Types & values:

- Does not support Java objects.
- Does not support `null` values.
- Only a handful of methods are supported for the String type as listed above
  * Methods for other Java objects are not supported.

Equality:

- The operator `==` will always compare for equality, rather than by reference.

Variable scope:

- Once a variable is declared, it is always considered to be in scope.

Visualization of for-loops:

- The visualization puts into 1 node the loop initialization, condition, and increment.
- That is, all the code inside the `()` of the loop is in 1 node
  * In reality, the increment happens at the end of the loop's iteration.

Handling of loops:

- Loops are entered only once during the path generation.
- So it is not as useful to display the incrementation at the end of the loop body.
- That's why we agreed to keep the loop initialization in 1 visualization node.

Switch expressions:

- The Enhanced switch syntax with `->` cannot be used as an expression
  * Can use a switch only as a statement.

Methods:

- Our tool analyzes only 1 given method.
- Does not support methods that call other methods.
