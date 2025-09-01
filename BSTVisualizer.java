import java.awt.*;
import java.util.*;
import java.util.List;
import javax.swing.*;

// TreeNode class
class TreeNode {
  int value;
  TreeNode left, right;
  int x, y;
  public TreeNode(int val) { this.value = val; }
}

// BinarySearchTree class
class BinarySearchTree {
  TreeNode root;
  public void insert(int value) { root = insertRec(root, value); }

  private TreeNode insertRec(TreeNode root, int value) {
    if (root == null)
      return new TreeNode(value);
    if (value < root.value)
      root.left = insertRec(root.left, value);
    else if (value > root.value)
      root.right = insertRec(root.right, value);
    return root;
  }

  public void delete(int value) { root = deleteRec(root, value); }

  private TreeNode deleteRec(TreeNode root, int value) {
    if (root == null)
      return null;
    if (value < root.value)
      root.left = deleteRec(root.left, value);
    else if (value > root.value)
      root.right = deleteRec(root.right, value);
    else {
      if (root.left == null)
        return root.right;
      else if (root.right == null)
        return root.left;
      root.value = minValue(root.right);
      root.right = deleteRec(root.right, root.value);
    }
    return root;
  }

  private int minValue(TreeNode node) {
    while (node.left != null)
      node = node.left;
    return node.value;
  }

  public boolean search(int value) { return searchNode(value) != null; }
  public TreeNode searchNode(int value) { return searchNodeRec(root, value); }
  private TreeNode searchNodeRec(TreeNode root, int value) {
    if (root == null)
      return null;
    if (root.value == value)
      return root;
    return value < root.value ? searchNodeRec(root.left, value) : searchNodeRec(root.right, value);
  }

  public TreeNode getRoot() { return root; }

  public List<TreeNode> getInOrderNodes() {
    List<TreeNode> list = new ArrayList<>();
    inOrderRec(root, list);
    return list;
  }

  private void inOrderRec(TreeNode node, List<TreeNode> list) {
    if (node != null) {
      inOrderRec(node.left, list);
      list.add(node);
      inOrderRec(node.right, list);
    }
  }

  public List<TreeNode> getPreOrderNodes() {
    List<TreeNode> list = new ArrayList<>();
    preOrderRec(root, list);
    return list;
  }

  private void preOrderRec(TreeNode node, List<TreeNode> list) {
    if (node != null) {
      list.add(node);
      preOrderRec(node.left, list);
      preOrderRec(node.right, list);
    }
  }

  public List<TreeNode> getPostOrderNodes() {
    List<TreeNode> list = new ArrayList<>();
    postOrderRec(root, list);
    return list;
  }

  private void postOrderRec(TreeNode node, List<TreeNode> list) {
    if (node != null) {
      postOrderRec(node.left, list);
      postOrderRec(node.right, list);
      list.add(node);
    }
  }
}

// TreePanel class
class TreePanel extends JPanel {
  private final BinarySearchTree bst;
  private List<TreeNode> highlightNodes = Collections.emptyList();
  TreeNode searchHighlightNode = null;
  private final Map<TreeNode, Point> nodePositions = new HashMap<>();

  public TreePanel(BinarySearchTree bst) {
    this.bst = bst;
    setBackground(Color.WHITE);
  }

  public void setHighlightNodes(List<TreeNode> nodes) {
    highlightNodes = nodes;
    repaint();
  }

  public void setSearchHighlightNode(TreeNode node) {
    searchHighlightNode = node;
    repaint();
  }

  @Override
  public Dimension getPreferredSize() {
    int depth = getTreeDepth(bst.getRoot());
    int nodeCount = countNodes(bst.getRoot());
    int width = Math.max(800, nodeCount * 80);
    int height = depth * 100 + 100;
    return new Dimension(width, height);
  }

  private int getTreeDepth(TreeNode node) {
    if (node == null)
      return 0;
    return 1 + Math.max(getTreeDepth(node.left), getTreeDepth(node.right));
  }

  private int countNodes(TreeNode node) {
    if (node == null)
      return 0;
    return 1 + countNodes(node.left) + countNodes(node.right);
  }

  private void assignCoordinates() {
    nodePositions.clear();
    int[] currentX = {0};
    assignCoordinatesRec(bst.getRoot(), 0, currentX);
  }

  private void assignCoordinatesRec(TreeNode node, int depth, int[] currentX) {
    if (node == null)
      return;
    assignCoordinatesRec(node.left, depth + 1, currentX);
    int x = currentX[0] * 80 + 40;
    int y = depth * 100 + 40;
    nodePositions.put(node, new Point(x, y));
    node.x = x;
    node.y = y;
    currentX[0]++;
    assignCoordinatesRec(node.right, depth + 1, currentX);
  }

  @Override
  protected void paintComponent(Graphics g) {
    super.paintComponent(g);
    TreeNode root = bst.getRoot();
    if (root == null)
      return;
    assignCoordinates();
    drawEdges(g, root);//draw connecting lines between nodes
    drawNodes(g, root);//draw the nodes themselves
  }

  private void drawEdges(Graphics g, TreeNode node) {
    if (node == null)
      return;
    // Get current node's coordinates from pre-calculated positions
    Point p = nodePositions.get(node);
    if (node.left != null) {
      Point leftP = nodePositions.get(node.left);
      g.setColor(Color.BLACK);
      g.drawLine(p.x, p.y, leftP.x, leftP.y); // Draw line from parent to left child
      drawEdges(g, node.left);
    }
    if (node.right != null) {
      Point rightP = nodePositions.get(node.right);
      g.setColor(Color.BLACK);
      g.drawLine(p.x, p.y, rightP.x, rightP.y); // Draw line from parent to right child
      drawEdges(g, node.right);
    }
  }

  private void drawNodes(Graphics g, TreeNode node) {
    if (node == null)
      return;
    drawNode(g, node);
    drawNodes(g, node.left);
    drawNodes(g, node.right);
  }

  private void drawNode(Graphics g, TreeNode node) {
    Point p = nodePositions.get(node);
    if (p == null)
      return;

    g.setFont(new Font("SansSerif", Font.BOLD, 14));

    if (node == searchHighlightNode) {
      g.setColor(Color.RED);
    } else if (searchHighlightNode == null && highlightNodes.contains(node)) {
      g.setColor(new Color(0xFF9800)); // Orange for traversal
    } else {
      g.setColor(new Color(0x4CAF50)); // Green default
    }

    g.fillOval(p.x - 20, p.y - 20, 40, 40);
    g.setColor(Color.BLACK);
    g.drawOval(p.x - 20, p.y - 20, 40, 40);
    g.setColor(Color.WHITE);
    String valStr = String.valueOf(node.value);
    FontMetrics fm = g.getFontMetrics();
    int strWidth = fm.stringWidth(valStr);
    g.drawString(valStr, p.x - strWidth / 2, p.y + fm.getAscent() / 2 - 2);
  }
}

// Main GUI
public class BSTVisualizer extends JFrame {
  private final BinarySearchTree bst = new BinarySearchTree();
  private final TreePanel treePanel = new TreePanel(bst);
  private final JTextField inputField = new JTextField(5);
  private final JTextArea outputArea = new JTextArea(6, 60);

  public BSTVisualizer() {
    setTitle("🌳 BST Visualizer");
    setSize(1000, 700);
    setDefaultCloseOperation(EXIT_ON_CLOSE);
    setLocationRelativeTo(null); // Centers the window
    setLayout(new BorderLayout());

    JPanel controlPanel = new JPanel();
    controlPanel.add(new JLabel("Value:"));
    controlPanel.add(inputField);

    JButton insertBtn = new JButton("Insert");
    JButton deleteBtn = new JButton("Delete");
    JButton searchBtn = new JButton("Search");
    JButton inOrderBtn = new JButton("In-order");
    JButton preOrderBtn = new JButton("Pre-order");
    JButton postOrderBtn = new JButton("Post-order");
    JButton clearBtn = new JButton("Clear Output");

    controlPanel.add(insertBtn);
    controlPanel.add(deleteBtn);
    controlPanel.add(searchBtn);
    controlPanel.add(inOrderBtn);
    controlPanel.add(preOrderBtn);
    controlPanel.add(postOrderBtn);
    controlPanel.add(clearBtn);

    add(controlPanel, BorderLayout.NORTH);

    JScrollPane treeScrollPane = new JScrollPane(treePanel);
    treeScrollPane.setPreferredSize(new Dimension(900, 500));
    add(treeScrollPane, BorderLayout.CENTER);

    outputArea.setEditable(false);
    outputArea.setFont(new Font("Consolas", Font.PLAIN, 14));
    add(new JScrollPane(outputArea), BorderLayout.SOUTH);

    insertBtn.addActionListener(e -> handleAction("insert"));
    deleteBtn.addActionListener(e -> handleAction("delete"));
    searchBtn.addActionListener(e -> handleSearch());
    clearBtn.addActionListener(e -> outputArea.setText(""));
    inOrderBtn.addActionListener(e -> startTraversal("in"));
    preOrderBtn.addActionListener(e -> startTraversal("pre"));
    postOrderBtn.addActionListener(e -> startTraversal("post"));
  }

  private void handleAction(String action) {
    try {
      int value = Integer.parseInt(inputField.getText().trim());
      switch (action) {
      case "insert" -> {
        bst.insert(value);
        output("✅ Inserted: " + value);
      }
      case "delete" -> {
        bst.delete(value);
        output("🗑️ Deleted: " + value);
      }
      }
      inputField.setText("");
      treePanel.setHighlightNodes(Collections.emptyList());
      treePanel.setSearchHighlightNode(null);
      treePanel.repaint();
    } catch (NumberFormatException e) {
      output("❌ Invalid number");
    }
  }

  private void handleSearch() {
    try {
      int value = Integer.parseInt(inputField.getText().trim());
      TreeNode node = bst.searchNode(value);
      if (node != null) {
        output("🔍 Found: " + value);
        // use new thread to avoid freezing the UI during the animation
        new Thread(() -> {
          treePanel.setSearchHighlightNode(node);
          treePanel.setHighlightNodes(Collections.emptyList());
          treePanel.repaint();
          try {
            Thread.sleep(1000);
          } catch (InterruptedException ignored) {
          }
          treePanel.setSearchHighlightNode(null);
          treePanel.repaint();
        }).start();
      } else {
        output("🔍 Not Found: " + value);
        treePanel.setSearchHighlightNode(null);
        treePanel.repaint();
      }
      inputField.setText("");
    } catch (NumberFormatException e) {
      output("❌ Invalid number");
    }
  }

  private void startTraversal(String type) {
    new Thread(() -> {
      List<TreeNode> nodes;
      if (type.equals("in")) {
        nodes = bst.getInOrderNodes();
        output("In-order: " + nodeValues(nodes));
      } else if (type.equals("pre")) {
        nodes = bst.getPreOrderNodes();
        output("Pre-order: " + nodeValues(nodes));
      } else {
        nodes = bst.getPostOrderNodes();
        output("Post-order: " + nodeValues(nodes));
      }

      for (TreeNode node : nodes) {
        if (treePanel.searchHighlightNode == null) {
          treePanel.setHighlightNodes(List.of(node));
          treePanel.repaint();
        }
        try {
          Thread.sleep(700);
        } catch (InterruptedException ignored) {
        }
      }
      treePanel.setHighlightNodes(Collections.emptyList());
      treePanel.repaint();
    }).start();
  }

  private String nodeValues(List<TreeNode> nodes) {
    StringBuilder sb = new StringBuilder();
    for (TreeNode n : nodes)
      sb.append(n.value).append(" ");
    return sb.toString().trim(); // Convert to string and remove trailing space
  }

  private void output(String message) {
    SwingUtilities.invokeLater(() -> outputArea.append(message + "\n"));
  }

  public static void main(String[] args) {
    SwingUtilities.invokeLater(() -> new BSTVisualizer().setVisible(true));
  }
}