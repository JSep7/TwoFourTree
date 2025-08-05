public class TwoFourTree {
    private class TwoFourTreeItem {
        int values = 1;
        int value1 = 0;                             // always exists.
        int value2 = 0;                             // exists iff the node is a 3-node or 4-node.
        int value3 = 0;                             // exists iff the node is a 4-node.
        boolean isLeaf = true;

        TwoFourTreeItem parent = null;              // parent exists iff the node is not root.
        TwoFourTreeItem leftChild = null;           // left and right child exist iff the note is a non-leaf.
        TwoFourTreeItem rightChild = null;
        TwoFourTreeItem centerChild = null;         // center child exists iff the node is a non-leaf 3-node.
        TwoFourTreeItem centerLeftChild = null;     // center-left and center-right children exist iff the node is a non-leaf 4-node.
        TwoFourTreeItem centerRightChild = null;

        // Checks if the tree contains exactly one value (Means it's a two node)
        public boolean isTwoNode() {
            return values == 1;
        }

        // Checks if the tree contains exactly two value (Means it's a three node)
        public boolean isThreeNode() {
            return values == 2;
        }

        // Checks if the tree contains exactly 3 value (Means it's a four node)
        public boolean isFourNode() {
            return values == 3;
        }

        // Checks if the current value is the node (No parent)
        public boolean isRoot() {
            return parent == null;
        }

        // Creates a new 2-node with one value. Initializes all pointers as null and marks node as leaf.
        public TwoFourTreeItem(int value1) {
            this.value1 = value1;
        }

        // Creates a 3-node with 2 values. Initializes all pointers as null and marks node as leaf.
        public TwoFourTreeItem(int value1, int value2) {
            this.value1 = value1;
            this.value2 = value2;
            this.values = 2;
        }

        // Creates a 4-node with 3 values. Initializes all pointers
        public TwoFourTreeItem(int value1, int value2, int value3) {
            this.value1 = value1;
            this.value2 = value2;
            this.value3 = value3;
            this.values = 3;
        }

        private void printIndents(int indent) {
            for(int i = 0; i < indent; i++) System.out.printf("  ");
        }

        public void printInOrder(int indent) {
            if(!isLeaf) leftChild.printInOrder(indent + 1);
            printIndents(indent);
            System.out.printf("%d\n", value1);
            if(isThreeNode()) {
                if(!isLeaf) centerChild.printInOrder(indent + 1);
                printIndents(indent);
                System.out.printf("%d\n", value2);
            } else if(isFourNode()) {
                if(!isLeaf) centerLeftChild.printInOrder(indent + 1);
                printIndents(indent);
                System.out.printf("%d\n", value2);
                if(!isLeaf) centerRightChild.printInOrder(indent + 1);
                printIndents(indent);
                System.out.printf("%d\n", value3);
            }
            if(!isLeaf) rightChild.printInOrder(indent + 1);
        }
    }

    TwoFourTreeItem root = null;

    /*
     * Splits a full (4-node) child during insertion
     * by promoting its middle value to the parent.
     * Creates two new child nodes and updates parent/child
     * pointers to maintain 2-4 tree properties. This function
     * allows the add function to properly split.
    */
    private void splitValue(TwoFourTreeItem parent, TwoFourTreeItem child) {
        TwoFourTreeItem leftNode = new TwoFourTreeItem(child.value1);
        TwoFourTreeItem rightNode = new TwoFourTreeItem(child.value3);
        leftNode.isLeaf = rightNode.isLeaf = child.isLeaf;

        // Checks if Child is not a leaf
        if (!child.isLeaf) {
            leftNode.leftChild = child.leftChild;
            leftNode.rightChild = child.centerLeftChild;
            rightNode.leftChild = child.centerRightChild;
            rightNode.rightChild = child.rightChild;
        }

        // Root split if it has no parents
        if (parent == null) {
            TwoFourTreeItem newRoot = new TwoFourTreeItem(child.value2);
            newRoot.isLeaf = false;
            root = newRoot;
            newRoot.leftChild = leftNode;
            newRoot.rightChild = rightNode;
            leftNode.parent = newRoot;
            rightNode.parent = newRoot;
            return;
        }

        // Splitting the parent's leftChild
        if (parent.leftChild == child) {
            if (parent.isTwoNode()) {
                parent.value2 = parent.value1;
                parent.value1 = child.value2;
                parent.centerChild = rightNode;
                parent.leftChild = leftNode;
                parent.values = 2;
            }
            else if (parent.isThreeNode()) {
                parent.value3 = parent.value2;
                parent.value2 = parent.value1;
                parent.value1 = child.value2;
                parent.centerRightChild = parent.centerChild;
                parent.centerChild = parent.centerLeftChild;
                parent.centerLeftChild = rightNode;
                parent.leftChild = leftNode;
                parent.values = 3;
            }
        }

        // Splitting the parent's centerChild
        else if (parent.centerChild == child) {
            if (parent.isTwoNode()) {
                parent.value2 = child.value2;
                parent.centerChild = leftNode;
                parent.rightChild = rightNode;
                parent.values = 2;
            }
            else if (parent.isThreeNode()) {
                parent.value3 = parent.value2;
                parent.value2 = child.value2;
                parent.centerRightChild = rightNode;
                parent.centerLeftChild = leftNode;
                parent.values = 3;
            }
        }

        // Splitting the parent's rightChild
        else if (parent.rightChild == child) {
            if (parent.isTwoNode()) {
                parent.value2 = child.value2;
                parent.centerChild = leftNode;
                parent.rightChild = rightNode;
                parent.values = 2;
            }
            else if (parent.isThreeNode()) {
                parent.value3 = child.value2;
                parent.centerLeftChild = parent.centerChild;
                parent.centerRightChild = leftNode;
                parent.rightChild = rightNode;
                parent.values = 3;
                parent.centerChild = null;
            }
        }

        // Always update parent pointers for new nodes
        leftNode.parent = parent;
        rightNode.parent = parent;
    }

    /*
     * Inserts a value into the 2-4 tree,
     * maintaining tree balance and structure.
     * Uses the split function to split any full nodes encountered
     * along the path to ensure valid insertion.
    */
    public boolean addValue(int value) {
        // Base Case
        if (root == null) {
            root = new TwoFourTreeItem(value);
            return true;
        }

        TwoFourTreeItem current = root;
        TwoFourTreeItem child = null;

        // Checks if it's a four node to split the values before traversing
        if (root.isFourNode()) {
            splitValue(null, root);
            current = root;
        }

        // Traverses the tree until current is not a leaf
        while (!current.isLeaf) {
            if (root.isFourNode()) {
                splitValue(null, root);
                current = root;
            }
            // Checks if it's a two, three, or four node and compares the value
            if (current.isTwoNode()) {
                if (value < current.value1) {
                    child = current.leftChild;
                }
                else {
                    child = current.rightChild;
                }
            }
            // Checks if it's a third node then sets it's children again
            else if (current.isThreeNode()) {
                if (value < current.value1) {
                    child = current.leftChild;
                }
                else if (value < current.value2) {
                    child = current.centerChild;
                }
                else {
                    child = current.rightChild;
                }
            }
            // Checks if it's a four node then sets its children
            else if (current.isFourNode()) {
                if (value < current.value1) {
                    child = current.leftChild;
                }
                else if (value < current.value2) {
                    child = current.centerLeftChild;
                }
                else if (value < current.value3) {
                    child = current.centerRightChild;
                }
                else {
                    child = current.rightChild;
                }
            }
            // Split if child is full before going down
            while (child.isFourNode()) { //Could be the issue as to why its stopping after 19
                splitValue(current, child);
                // Recalculate child selection after split
                if (current.isTwoNode()) {
                    if (value < current.value1) {
                        child = current.leftChild;
                    }
                    else {
                        child = current.rightChild;
                    }
                }
                else if (current.isThreeNode()) {
                    if (value < current.value1) {
                        child = current.leftChild;
                    }
                    else if (value < current.value2) {
                        child = current.centerChild;
                    }
                    else {
                        child = current.rightChild;
                    }
                }
                else if (current.isFourNode()) {
                    if (value < current.value1) {
                        child = current.leftChild;
                    }
                    else if (value < current.value2) {
                        child = current.centerLeftChild;
                    }
                    else if (value < current.value3) {
                        child = current.centerRightChild;
                    }
                    else {
                        child = current.rightChild;
                    }
                }
            }
            current = child;
        }

        // If we get here current is a leaf and checks for duplicates
        if (value == current.value1) {
            return false;
        }

        if (current.isThreeNode() && value == current.value2) {
            return false;
        }
        if (current.isFourNode() && value == current.value3) {
            return false;
        }

        // Insert in sorted order
        if (current.isTwoNode()) {
            if (value < current.value1) {
                current.value2 = current.value1;
                current.value1 = value;
            }
            else {
                current.value2 = value;
            }
            current.values = 2;
            return true;
        }
        else if (current.isThreeNode()) {
            if (value < current.value1) {
                current.value3 = current.value2;
                current.value2 = current.value1;
                current.value1 = value;
            }
            else if (value < current.value2) {
                current.value3 = current.value2;
                current.value2 = value;
            }
            else {
                current.value3 = value;
            }
            current.values = 3;
            return true;
        }
        // Returns false if all the cases don't go through
        return false;
    }


    /*
     * Checks whether a given value exists in the 2-4 tree.
     * Traverses the tree and returns true if found, false otherwise.
    */
    public boolean hasValue(int value) {
        TwoFourTreeItem currentNode = root;

        // Traverses the tree to see if it is in the tree checks all cases
        while (currentNode != null) {
            // While traversing checks if it's a two, three, or four node and checks if the values equals
            if (currentNode.isTwoNode()) {
                if (value == currentNode.value1){
                    return true;
                }
                else if (value < currentNode.value1) {
                    currentNode = currentNode.leftChild;
                }
                else {
                    currentNode = currentNode.rightChild;
                }
            }
            // Checks of it's a three node and if it's the root or any of its children values
            else if (currentNode.isThreeNode()) {
                if (value == currentNode.value2 || value == currentNode.value1) {
                    return true;
                }
                else if (value < currentNode.value1) {
                    currentNode = currentNode.leftChild;
                }
                else if (value < currentNode.value2) {
                    currentNode = currentNode.centerChild;
                }
                else {
                    currentNode = currentNode.rightChild;
                }
            }
            // Checks if its a four node with the root values and if not checks if it's any of the children
            else if (currentNode.isFourNode()) {
                if (value == currentNode.value3 || value == currentNode.value2 || value == currentNode.value1){
                    return true;
                }
                else if (value < currentNode.value1) {
                    currentNode = currentNode.leftChild;
                }
                else if (value < currentNode.value2) {
                    currentNode = currentNode.centerLeftChild;
                }
                else if (value < currentNode.value3) {
                    currentNode = currentNode.centerRightChild;
                }
                else {
                    currentNode = currentNode.rightChild;
                }
            }
        }
        return false;
    }

    // Will delete the target value we want
    public boolean deleteValue(int value) {
        // If it’s not in the tree, nothing to do
        if (!hasValue(value)) {
            return false;
        }

        // Store the old nodes the removes it
        TwoFourTreeItem oldRoot = root;
        root = null;

        mergeDelete(oldRoot, value);
        return false;
    }

    /*
     * Helps the delete value with the traversal
     * and deletion and balance IMPORTANT: This function along with
     * delete value are incorrect but everything else is correctly working.
     * I couldn't get it to work / I dont understand it well enough.
     */
    private void mergeDelete(TwoFourTreeItem node, int value) {
        if (node == null) {
            return;
        }

        // Traverses the left subtree
        if (!node.isLeaf) {
            mergeDelete(node.leftChild, value);
        }

        // Inserts key using add value function
        if (node.value1 != value) {
            addValue(node.value1);
        }

        // If node has a second key handles the middle and key
        if (node.values >= 2) {
            if (!node.isLeaf) {
                if (node.isThreeNode()) {
                    mergeDelete(node.centerChild, value);
                } else {
                    mergeDelete(node.centerLeftChild, value);
                }
            }
            if (node.value2 != value) {
                addValue(node.value2);
            }
        }

        // If it's a 4 node hands the two subtrees to the right
        if (node.values == 3) {
            if (!node.isLeaf) {
                mergeDelete(node.centerRightChild, value);
            }
            if (node.value3 != value) {
                addValue(node.value3);
            }
        }

        // Traverses the right subtree
        if (!node.isLeaf) {
            mergeDelete(node.rightChild, value);
        }
    }

    public void printInOrder() {
        if(root != null) root.printInOrder(0);
    }

    public TwoFourTree() {
    }
}