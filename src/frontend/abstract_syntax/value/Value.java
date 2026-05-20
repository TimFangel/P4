package frontend.abstract_syntax.value;

import ir_test.TestValue;

public sealed interface Value permits Bool, FloatNum, IntNum, TestValue {

}
