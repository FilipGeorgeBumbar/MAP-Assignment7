package model.expressions;

import model.adt.MyIDictionary;
import model.adt.MyIHeap;
import model.exceptions.MyException;
import model.values.RefValue;
import model.values.Value;
import model.types.IType;
import model.types.RefType;

/**
 * Expression for reading the value stored at a heap address.  The
 * expression takes a sub-expression that must evaluate to a
 * {@link RefValue}.  The address contained in the reference is
 * looked up in the heap and the associated value is returned.  If
 * the address is not defined in the heap an exception is thrown.
 */
public class ReadHeapExp implements IExp {
    private final IExp exp;

    /**
     * Construct a new read-heap expression for the given sub-expression.
     *
     * @param exp the expression whose evaluation yields a reference
     */
    public ReadHeapExp(IExp exp) {
        this.exp = exp;
    }

    @Override
    public Value eval(MyIDictionary<String, Value> tbl, MyIHeap heap) throws MyException {
        Value v = exp.eval(tbl, heap);
        if (!(v instanceof RefValue)) {
            throw new MyException("Argument of readHeap is not a RefValue");
        }
        RefValue refVal = (RefValue) v;
        int addr = refVal.getAddress();
        if (!heap.isDefined(addr)) {
            throw new MyException("Heap does not contain address " + addr);
        }
        return heap.get(addr);
    }

    @Override
    public IExp deepCopy() {
        return new ReadHeapExp(exp.deepCopy());
    }

    @Override
    public IType typecheck(MyIDictionary<String, IType> typeEnv) throws MyException {
        // The subexpression must be of reference type; return its inner type
        IType type = exp.typecheck(typeEnv);
        if (type instanceof RefType) {
            RefType ref = (RefType) type;
            return ref.getInner();
        } else {
            throw new MyException("The rH argument is not a RefType");
        }
    }

    @Override
    public String toString() {
        return "rH(" + exp.toString() + ")";
    }
}