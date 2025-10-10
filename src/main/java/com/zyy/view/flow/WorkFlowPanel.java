package com.zyy.view.flow;

import com.zyy.flow.BatchInputHeaderModule;
import com.zyy.flow.InputHeaderModule;
import com.zyy.flow.ModuleCollection;
import com.zyy.flow.ModuleInfo;
import com.zyy.flow.OutputModule;
import com.zyy.flow.WorkModuleFactory;
import com.zyy.flow.Workflow;
import com.zyy.flow.WorkflowManager;
import com.zyy.flow.WorkModule;
import com.zyy.flow.WorkModuleLinker;
import com.zyy.flow.WorkflowTemplate;
import com.zyy.utils.Application;
import com.zyy.view.ActionMenuItem;
import com.zyy.view.module.ArrowComponent;
import com.zyy.view.module.ArrowTemplate;
import com.zyy.view.module.BatchInputModuleComponent;
import com.zyy.view.module.InputModuleComponent;
import com.zyy.view.module.ModuleComponent;
import com.zyy.view.module.ModuleTemplate;
import com.zyy.view.module.OutputModuleComponent;
import com.zyy.view.module.WorkModuleComponent;
import com.zyy.view.renderer.Theme;

import javax.swing.JDialog;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import java.awt.BasicStroke;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.RenderingHints;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.Transferable;
import java.awt.datatransfer.UnsupportedFlavorException;
import java.awt.dnd.DnDConstants;
import java.awt.dnd.DropTarget;
import java.awt.dnd.DropTargetDragEvent;
import java.awt.dnd.DropTargetDropEvent;
import java.awt.dnd.DropTargetEvent;
import java.awt.dnd.DropTargetListener;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionListener;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * 工作流程视图面板
 *
 * @author 赵远洋
 * @version 1.0
 * @date 2024/11/11
 */
public class WorkFlowPanel extends JPanel implements DropTargetListener {

    private final List<WorkModuleComponent> moduleList = new ArrayList<>();
    private final List<ArrowComponent> arrowList = new ArrayList<>();

    //弹出菜单
    private JPopupMenu popupMenu;

    private final Dimension minDimension = new Dimension();
    private BufferedImage image = null;
    private Graphics2D g2 = null;
    private final BasicStroke dashedStroke = new BasicStroke(
            1, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 1, new float[]{10, 5}, 0);
    private final BasicStroke lineStroke = new BasicStroke(1);

    //标识是否可以拖拽,全选等
    private boolean canDrug = false;
    private boolean selectedAll = false;
    private int lastX, lastY;
    private final List<WorkModuleComponent> selectedModuleList = new ArrayList<>();
    //用于指示正在鼠标拖拽进行新建的箭头
    private ArrowComponent newArrow = null;
    private ArrowComponent selectedArrow = null;

    //定时器，每隔指定时间就更新一次画面
    private final Timer timer;
    private ActionMenuItem selectItem;
    private ActionMenuItem deleteItem;
    private ActionMenuItem moduleParameterItem;

    /**
     * 构造方法，创建此类实例对象
     */
    public WorkFlowPanel() {
        initListener();
        initPopupMenu();

        //创建DropTarget实例，这里是接收鼠标拖放源的地方
        new DropTarget(this, DnDConstants.ACTION_COPY_OR_MOVE, this);

        timer = new Timer(50, (_) -> repaint());
        timer.start();
    }

    /**
     * 根据指定的模块名称和位置，创建一个模块对像并添加到集合中
     *
     * @param moduleName {@link String}
     * @param x          int
     * @param y          int
     */
    private WorkModuleComponent addWorkModule(String moduleName, int x, int y) {
        ModuleInfo moduleInfo = ModuleCollection.moduleInfos.get(moduleName);
        if (moduleInfo == null) {
            JOptionPane.showMessageDialog(this,
                    Application.getString("workFlowPanel.addModule.error1"));
            return null;
        }
        //检查是否已经创建头输入模块，如果已经创建，则不能重复创建
        if (moduleName.equals(InputHeaderModule.tag) || moduleName.equals(BatchInputHeaderModule.tag)) {
            for (WorkModuleComponent component : moduleList) {
                if (component instanceof InputModuleComponent) {
                    JOptionPane.showMessageDialog(this,
                            Application.getString("workFlowPanel.addModule.error2"));
                    return null;
                }
            }
        }
        //检查是否已经创建输出模块，如果已经创建，则不能重复创建
        if (moduleName.equals(OutputModule.tag)) {
            for (WorkModuleComponent component : moduleList) {
                if (component instanceof OutputModuleComponent) {
                    JOptionPane.showMessageDialog(this,
                            Application.getString("workFlowPanel.addModule.error3"));
                    return null;
                }
            }
        }

        //todo
        WorkModule module = WorkModuleFactory.createWorkModule(moduleName);
        WorkModuleComponent component = WorkModuleFactory.createWorkModuleComponent(moduleName, x, y);
        if (module == null) {
            JOptionPane.showMessageDialog(this,
                    Application.getString("workFlowPanel.addModule.error4"));
            return null;
        }
        component.setWorkModule(module);
        this.moduleList.add(component);
        //刷新工作台大小
        freshPanelSize();
        return component;
    }

    //向工作流中添加一个正式的箭头，并且给目标模块的目标输入头设置输入参数
    private void addArrow(WorkModuleComponent targetComponent, int index) {
        //首先检查此箭头的创建是否会形成闭环，如果形成，则不可创建
        if (checkLinkLoop(newArrow.getStartComponent(), targetComponent)) {
            JOptionPane.showMessageDialog(this,
                    Application.getString("workFlowPanel.addArrow.error1"));
            return;
        }

        WorkModuleComponent startComponent = newArrow.getStartComponent();
        int startIndex = newArrow.getStartIndex();
        String label = newArrow.getLabel();
        newArrow = null;
        String targetValue = startComponent.getOutputFormatByIndex(startIndex);
        if (targetValue == null) {
            JOptionPane.showMessageDialog(this,
                    Application.getString("workFlowPanel.addArrow.error2"));
            return;
        }
        int realIndex = targetComponent.getWorkModule().setInput(targetValue, index, true);
        //将目标模块的输入箭头初始化
        ArrowComponent arrow = new ArrowComponent(startComponent, startIndex,
                targetComponent, realIndex, label);
        this.arrowList.add(arrow);
        //如果模块是输出头，还需要每次连接一个新箭头后就更新下输入输出头数量
        if (targetComponent instanceof OutputModuleComponent outputComponent) {
            outputComponent.updateModuleIOs();
            //更新一次箭头
            updateArrows();
        }
    }

    //向面板中添加一个工作流模板
    private void addWorkflowTemplate(String templateName, int x, int y) {
        //首先检查当前工作台中是否存在组件信息，如果存在，则提示是否清空工作台
        if (!moduleList.isEmpty()) {
            int option = JOptionPane.showConfirmDialog(this,
                    Application.getString("workFlowPanel.addTemplate.error1"));
            if (option == JOptionPane.YES_OPTION) {
                this.moduleList.clear();
                this.arrowList.clear();
            } else {
                return;
            }
        }
        //然后根据工作流模板逐一创建各个模块和箭头
        WorkflowTemplate template = ModuleCollection.templateMap.get(templateName);
        if (template == null) {
            JOptionPane.showMessageDialog(this,
                    Application.getString("workFlowPanel.addTemplate.error2"));
            return;
        }
        if (template.getModuleTemplateList().isEmpty()) {
            return;
        }
        //创建所有的模块组件
        int deltaX = x - template.getModuleTemplateList().getFirst().getX();
        int deltaY = y - template.getModuleTemplateList().getFirst().getY();
        for (ModuleTemplate moduleTemplate : template.getModuleTemplateList()) {
            WorkModuleComponent component = addWorkModule(moduleTemplate.getModuleName(),
                    moduleTemplate.getX() + deltaX,
                    moduleTemplate.getY() + deltaY);
            if (component == null) {
                //如果创建失败，则全部清空
                moduleList.clear();
                return;
            } else {
                //如果创建成功，则将模板保存的参数也赋值给模块对象
                component.getWorkModule().restoreParametersByTemplate(moduleTemplate.getParameterList());
            }
        }
        //创建所有的箭头
        for (ArrowTemplate arrowTemplate : template.getArrowTemplateList()) {
            WorkModuleComponent startComponent = moduleList.get(arrowTemplate.getStartModuleIndex());
            WorkModuleComponent endComponent = moduleList.get(arrowTemplate.getEndModuleIndex());
            newArrow = new ArrowComponent(startComponent, arrowTemplate.getStartIndex(),
                    startComponent.getOutputFormatByIndex(arrowTemplate.getStartIndex()));

            addArrow(endComponent, arrowTemplate.getEndIndex());
        }
    }

    //顺着箭头的末端遍历，如果闭环，则返回true
    private boolean checkLinkLoop(WorkModuleComponent startComponent, WorkModuleComponent endComponent) {
        //将一个模块作为输出，找到链接的所有下级模块
        for (ArrowComponent arrow : arrowList) {
            if (endComponent == arrow.getStartComponent()) {
                if (arrow.getEndComponent() == startComponent) {
                    return true;
                } else {
                    return checkLinkLoop(startComponent, arrow.getEndComponent());
                }
            }
        }
        return false;
    }

    //初始化弹出菜单
    private void initPopupMenu() {
        MenuActionListener listener = new MenuActionListener();
        popupMenu = new JPopupMenu();
        selectItem = new ActionMenuItem(
                Application.getString("workFlowPanel.popupMenu.selectAll"),
                "全选", listener);
        popupMenu.add(selectItem);
        deleteItem = new ActionMenuItem(
                Application.getString("workFlowPanel.popupMenu.delete"),
                "删除选中", listener);
        popupMenu.add(deleteItem);
        moduleParameterItem = new ActionMenuItem(
                Application.getString("workFlowPanel.popupMenu.parameter"),
                "模块参数", listener);
        popupMenu.add(moduleParameterItem);
    }

    /**
     * 创建一个工作流
     *
     * @return {@link Workflow}
     */
    public Workflow createWorkFlow() {
        //从所有的模块列表和箭头列表中进行逐步连接，形成一个工作流对象
        //所有的连接信息都保存在箭头信息中,因此从箭头中获取链接信息
        boolean result;
        List<ArrowComponent> realLinkList = checkLink();
        if (realLinkList == null) {
            return null;
        }
        Workflow workFlow = new Workflow();
        //先将各个模块状态复原
        for (WorkModuleComponent component : moduleList) {
            component.reset();
        }
        //根据箭头链接建立工作流程
        WorkModuleComponent parentComponent = null;
        //先找到输入头模块
        for (WorkModuleComponent component : moduleList) {
            if (component instanceof InputModuleComponent) {
                component.setEnable(true);
                result = workFlow.addModule(component.getWorkModule(), null);
                if (!result) {
                    JOptionPane.showMessageDialog(this,
                            Application.getString("workFlowPanel.createFlow.error1"));
                    return null;
                }
                parentComponent = component;
                break;
            }
        }

        result = linkWorkFlow(realLinkList, workFlow, parentComponent);
        if (!result) {
            JOptionPane.showMessageDialog(this,
                    Application.getString("workFlowPanel.createFlow.error1"));
            //创建工作流失败，将状态调整为可用状态
            for (WorkModuleComponent component : moduleList) {
                component.setEnable(true);
            }
            return null;
        }

        //再创建模块间的连接器
        for (ArrowComponent arrow : realLinkList) {
            WorkModuleLinker linker = new WorkModuleLinker(
                    arrow.getStartComponent().getWorkModule(),
                    arrow.getStartIndex(),
                    arrow.getEndComponent().getWorkModule(),
                    arrow.getEndIndex());
            workFlow.addLinker(linker);
        }
        return workFlow;
    }

    /**
     * 保存工作流
     */
    public void saveWorkFlow() {
        if (moduleList.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    Application.getString("workFlowPanel.saveFlow.error1"));
            return;
        }
        //保存工作流为模板，并不是要运行它，因此不必检查逻辑是否正常
        //因此保存所有的模块和所有的箭头，并维持其坐标不变
        WorkflowTemplate template = new WorkflowTemplate();
        for (int i = 0; i < moduleList.size(); i++) {
            WorkModuleComponent component = moduleList.get(i);
            ModuleTemplate moduleTemplate = new ModuleTemplate();
            moduleTemplate.setModuleName(component.getWorkModule().getModuleInfo().getName());
            moduleTemplate.setX(component.getX());
            moduleTemplate.setY(component.getY());
            moduleTemplate.setIndex(i);
            moduleTemplate.setParameterList(component.getWorkModule().getParameterList());
            template.getModuleTemplateList().add(moduleTemplate);
        }
        for (ArrowComponent arrow : arrowList) {
            if (arrow.getStartComponent() instanceof InputModuleComponent) {
                //如果箭头是输入头，则此箭头不计入模板中，因为下次运行时的输入头模块具体参数未知
                continue;
            }
            ArrowTemplate arrowTemplate = new ArrowTemplate();
            arrowTemplate.setStartModuleIndex(moduleList.indexOf(arrow.getStartComponent()));
            arrowTemplate.setStartIndex(arrow.getStartIndex());
            arrowTemplate.setEndModuleIndex(moduleList.indexOf(arrow.getEndComponent()));
            arrowTemplate.setEndIndex(arrow.getEndIndex());
            template.getArrowTemplateList().add(arrowTemplate);
        }
        SaveWorkFlowTemplateDialog.showDialog(SwingUtilities.getWindowAncestor(this), template);
    }

    /**
     * 根据{@link WorkModule}找到对应的{@link WorkModuleComponent}对象，将其状态修改为对应状态
     *
     * @param module {@link WorkModule}
     * @param status {@link com.zyy.view.module.ModuleComponent.ModuleStatus}
     */
    public void updateModuleStatus(WorkModule module, ModuleComponent.ModuleStatus status) {
        for (WorkModuleComponent component : moduleList) {
            if (component.getWorkModule() == module) {
                switch (status) {
                    case running -> component.setRunning(true);
                    case completed -> component.setCompleted(true);
                    case error -> component.setError(true);
                }
            }
        }
    }

    /**
     * 重置所有模块的信息，包括输入输出信息和运行时状态
     */
    public void resetModulesInfo() {
        for (WorkModuleComponent component : moduleList) {
            component.resetRunStatus();
            component.getWorkModule().clearIOInfo();
        }
    }

    //首先检查所有模块和链接是否正确
    private List<ArrowComponent> checkLink() {

        //1.检查是否有模块
        if (moduleList.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    Application.getString("workFlowPanel.createFlow.error2"));
            return null;
        }
        //2.检查是否创立了输入头
        boolean hasHeader = false;
        for (WorkModuleComponent component : moduleList) {
            if (component instanceof InputModuleComponent) {
                hasHeader = true;
                break;
            }
        }
        if (!hasHeader) {
            JOptionPane.showMessageDialog(this,
                    Application.getString("workFlowPanel.createFlow.error3"));
            return null;
        }
        //2.检查是否创立了输出头
        boolean hasTail = false;
        for (WorkModuleComponent component : moduleList) {
            if (component instanceof OutputModuleComponent) {
                hasTail = true;
                break;
            }
        }
        if (!hasTail) {
            JOptionPane.showMessageDialog(this,
                    Application.getString("workFlowPanel.createFlow.error4"));
            return null;
        }
        //3.检查是否建立了连接
        List<ArrowComponent> realLinks = new ArrayList<>();
        for (ArrowComponent arrowComponent : arrowList) {
            if (arrowComponent.isAvailable()) {
                realLinks.add(arrowComponent);
            }
        }
        if (realLinks.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    Application.getString("workFlowPanel.createFlow.error5"));
            return null;
        }
        //4.检查是否从模块头建立了连接
        boolean hasHeaderLink = false;
        for (ArrowComponent arrow : realLinks) {
            if (arrow.getStartComponent() instanceof InputModuleComponent) {
                hasHeaderLink = true;
                break;
            }
        }
        if (!hasHeaderLink) {
            JOptionPane.showMessageDialog(this,
                    Application.getString("workFlowPanel.createFlow.error6"));
            return null;
        }
        //4.检查是否输出端建立了连接
        boolean hasTailLink = false;
        for (ArrowComponent arrow : realLinks) {
            if (arrow.getEndComponent() instanceof OutputModuleComponent) {
                hasTailLink = true;
                break;
            }
        }
        if (!hasTailLink) {
            JOptionPane.showMessageDialog(this,
                    Application.getString("workFlowPanel.createFlow.error7"));
            return null;
        }
        return realLinks;
    }

    //建立工作流，从输入头开始联通的模块设置为可用状态，否则状态为不可用
    private boolean linkWorkFlow(List<ArrowComponent> realLinkList, Workflow workFlow, WorkModuleComponent parentComponent) {
        //从parentComponent开始，逐个查找联通它的子模块
        boolean result = true;
        for (ArrowComponent arrow : realLinkList) {
            WorkModuleComponent startComponent = arrow.getStartComponent();
            WorkModuleComponent endComponent = arrow.getEndComponent();
            if (startComponent == parentComponent) {
                result = workFlow.addModule(endComponent.getWorkModule(), parentComponent.getWorkModule());
                if (result) {
                    //连接成功后，将子模块的状态设置为可用状态
                    endComponent.setEnable(true);
                    //如果连接成功，深度连接，以当前子模块为父模块，接着往深度中搜索，直至不满足而返回
                    result = linkWorkFlow(realLinkList, workFlow, endComponent);
                    if (!result) {
                        //如果连接失败，则返回false
                        return result;
                    }
                } else {
                    return result;
                }
            }
        }
        return result;
    }

    /**
     * 停止绘画
     */
    public void disposePanel() {
        if (timer != null && timer.isRunning()) {
            timer.stop();
        }
    }

    //添加事件监听器
    private void initListener() {
        this.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                freshPanelSize();
                image = new BufferedImage(getWidth(), getHeight(), BufferedImage.TYPE_INT_RGB);
                g2 = image.createGraphics();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

            }
        });
        this.addMouseMotionListener(new MouseMotionListener() {
            @Override
            public void mouseDragged(MouseEvent e) {
                if (canDrug && !selectedModuleList.isEmpty()) {
                    //如果可以拖拽
                    setCursor(Cursor.getPredefinedCursor(Cursor.MOVE_CURSOR));
                    for (WorkModuleComponent component : selectedModuleList) {
                        component.setX(component.getLastX() + e.getX() - lastX);
                        component.setY(component.getLastY() + e.getY() - lastY);
                        //每拖拽一个组件，就更新箭头一次，显得箭头实时跟随指定的组件
                        updateArrows();
                    }
                } else if (newArrow != null) {
                    //如果是可以创建一个箭头，则随着拖拽不断更新该箭头的目标点
                    newArrow.setTargetX(e.getX());
                    newArrow.setTargetY(e.getY());
                    //拖拽时检查当前点是否在某个输入点上，如果在，则该输入点高亮显示，并且返回
                    Point point = e.getPoint();
                    for (WorkModuleComponent component : moduleList) {
                        if (component instanceof OutputModuleComponent) {
                            //输出端，创建箭头时不需要检查输入头，连接上模块就算
                            component.setFocused(component.getRectangle().contains(point));
                        } else {
                            int inputIndex = component.checkInputFocused(point);
                            component.setInputFocused(inputIndex);
                        }
                    }
                }
            }

            @Override
            public void mouseMoved(MouseEvent e) {
                setToolTipText("");
                Point point = e.getPoint();
                //1. 遍历检查鼠标是否在各个模块上
                for (WorkModuleComponent component : moduleList) {
                    if (component.getRectangle().contains(point)) {
                        component.setFocused(true);
                        setToolTipText(component.getTipMessage());
                    } else {
                        component.setFocused(false);
                        //如果不在模块主体上，检查是否在输入或输出头上
                        int inputIndex = component.checkInputFocused(point);
                        component.setInputFocused(inputIndex);
                        if (inputIndex != -1) {
                            setToolTipText(component.getInputValueByIndex(inputIndex));
                        } else {
                            //这样做尽量减少代码的运行量，如果已经在输入头上了，肯定不会在输出上了
                            int outputIndex = component.checkOutputFocused(point);
                            component.setOutputFocused(outputIndex);
                            if (outputIndex != -1) {
                                setToolTipText(component.getOutputInfoByIndex(outputIndex));
                            }
                        }
                    }
                }
                //2.遍历鼠标是否在箭头上
                for (ArrowComponent arrow : arrowList) {
                    arrow.setFocused(arrow.checkSelected(point));
                }
            }
        });
        this.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                clearSelectedList();
                Point point = e.getPoint();
                //1.是否选中模块
                boolean selected = checkSelectedWorkModuleComponent(point);
                //2.是否选中箭头
                if (!selected) {
                    selectedArrow = null;
                    for (ArrowComponent arrow : arrowList) {
                        if (arrow.checkSelected(point) && selectedArrow == null) {
                            arrow.setSelected(true);
                            selectedArrow = arrow;
                            selected = true;
                        } else {
                            arrow.setSelected(false);
                        }
                    }
                }
                if (SwingUtilities.isLeftMouseButton(e)) {
                    //3.是否选中输出头，需要满足当前工作流没有工作
                    if (!selected && !WorkflowManager.getInstance().isRunning()) {
                        checkCreateArrowStarted(point);
                    }
                    //记录标识
                    canDrug = true;
                    lastX = e.getX();
                    lastY = e.getY();
                }
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                //1.不论释放的哪个按键，都停止拖拽，恢复游标状态
                setCursor(Cursor.getPredefinedCursor(Cursor.DEFAULT_CURSOR));
                canDrug = false;
                //2.释放时检查箭头是否能够合理创建
                checkCreateArrowCompleted(e.getPoint());
                //3.检查是否符合右键弹出菜单
                if (WorkflowManager.getInstance().isRunning()) {
                    //如果正在运行，则当前工作台不再弹出菜单
                    return;
                }
                if (SwingUtilities.isRightMouseButton(e) &&
                        (!selectedModuleList.isEmpty() || selectedArrow != null)) {
                    popupMenu.show(WorkFlowPanel.this, e.getX(), e.getY());
                }
            }
        });
    }

    //释放按键时检查按键是否在输入头上，如果在，则可以创建，否则取消
    private void checkCreateArrowCompleted(Point point) {
        if (newArrow != null) {
            //检查释放按钮时是否在输入头上
            for (WorkModuleComponent component : moduleList) {
                int inputIndex = -1;
                if (component instanceof OutputModuleComponent) {
                    if (component.getRectangle().contains(point)) {
                        //如果选中了输出头作为箭头的终点，不需要选择
                        //具体的输入头，只需要告诉输出模块要创建连接即可
                        inputIndex = Integer.MAX_VALUE;
                    }
                } else {
                    inputIndex = component.checkInputFocused(point);
                }
                if (inputIndex != -1 && component != newArrow.getStartComponent()) {
                    addArrow(component, inputIndex);
                    break;
                }
            }
            if (newArrow != null) {
                //表示释放鼠标按键时没有选中输入头，则此次拖拽创建箭头失效
                newArrow = null;
            }
        }
    }

    //检查按下的位置是否是输出头，如果是，则创建一个箭头，开始准备拖拽到目标模块的输入头上
    private void checkCreateArrowStarted(Point point) {
        //如果按下时没有选中的组件，则检查是否在输出上按下了
        for (WorkModuleComponent component : moduleList) {
            if (component instanceof OutputModuleComponent) {
                //输出模块不允许再向外引出箭头连接其他模块
                continue;
            }
            int outputIndex = component.checkOutputFocused(point);
            component.setOutputFocused(outputIndex);
            if (outputIndex != -1) {
                newArrow = new ArrowComponent(component, outputIndex,
                        component.getOutputFormatByIndex(outputIndex));
            }
        }
    }

    //检查是否在鼠标按下的位置选中了模块
    private boolean checkSelectedWorkModuleComponent(Point point) {
        //遍历检查鼠标是否按在某个模块上
        WorkModuleComponent selectedComponent = null;
        for (WorkModuleComponent component : moduleList) {
            if (component.getRectangle().contains(point)) {
                selectedComponent = component;
                break;
            }
        }
        if (selectedComponent != null) {
            if (selectedAll) {
                //表示要拖动全部了
                selectedModuleList.addAll(moduleList);
                for (WorkModuleComponent component : selectedModuleList) {
                    component.setSelected(true);
                    component.setLastX(component.getX());
                    component.setLastY(component.getY());
                }
            } else {
                //如果不是全部选中，那就是选中一个
                selectedModuleList.add(selectedComponent);
                selectedComponent.setSelected(true);
                selectedComponent.setLastX(selectedComponent.getX());
                selectedComponent.setLastY(selectedComponent.getY());
            }
            return true;
        } else {
            //如果当前没有选中的，将已经选中的给全部置为未选中
            selectedAll = false;
            return false;
        }
    }

    /**
     * 根据工作台中模块的位置，调整工作台大小
     */
    private void freshPanelSize() {
        minDimension.width = 0;
        minDimension.height = 0;
        for (WorkModuleComponent component : moduleList) {
            if (component.getX() + component.getWidth() > minDimension.width) {
                minDimension.width = component.getX() + component.getWidth();
            }
            if (component.getY() + component.getHeight() > minDimension.height) {
                minDimension.height = component.getY() + component.getHeight();
            }
        }
        minDimension.width += 10;
        minDimension.height += 10;
        this.setMinimumSize(minDimension);
        this.setMaximumSize(new Dimension(Math.max(getWidth(), minDimension.width),
                Math.max(getHeight(), minDimension.height)));
        this.setPreferredSize(getMaximumSize());
        this.revalidate();
    }

    @Override
    public void paintComponent(Graphics g) {
        if (image == null) {
            g.setColor(Theme.viewBackground);
            g.fillRect(0, 0, getWidth(), getHeight());
            return;
        }

        g2.setColor(Theme.viewBackground);
        g2.fillRect(0, 0, image.getWidth(), image.getHeight());
        //首先绘制背景网格
        g2.setColor(Theme.workFlowPanelGridColor);
        g2.setStroke(lineStroke);
        g2.drawRect(0, 0, image.getWidth() - 2, image.getHeight() - 2);
        g2.setStroke(dashedStroke);
        int row = image.getHeight() / 25;
        int col = image.getWidth() / 25;
        for (int i = 0; i <= row; i++) {
            g2.drawLine(0, i * 25, getWidth(), i * 25);
        }
        for (int i = 0; i <= col; i++) {
            g2.drawLine(i * 25, 0, i * 25, getHeight());
        }
        //绘制箭头和各个模块
        for (ArrowComponent component : arrowList) {
            component.paintComponent(g2);
        }
        for (WorkModuleComponent component : moduleList) {
            component.paintComponent(g2);
        }
        //绘制正在创建的新箭头
        if (newArrow != null) {
            newArrow.paintComponent(g2);
        }

        g.drawImage(image, 0, 0, null);
    }

    //清空选中的模块列表
    private void clearSelectedList() {
        for (WorkModuleComponent component : moduleList) {
            component.setSelected(false);
        }
        selectedModuleList.clear();
    }

    //删除选中的模块
    private void deleteSelectedModule() {
        //首先将选中列表清空
        selectedModuleList.clear();
        moduleList.removeIf(ModuleComponent::isSelected);
        //1.检查箭头是否还有必要存在
        for (int i = 0; i < arrowList.size(); i++) {
            ArrowComponent arrow = arrowList.get(i);
            if (!moduleList.contains(arrow.getStartComponent()) ||
                    !moduleList.contains(arrow.getEndComponent())) {
                //如果该箭头没有头或者没有尾，则应该删除
                arrowList.remove(arrow);
                i--;
                //但还需要进一步检查该箭头的尾是否是输出模块，如果是输出模块，
                //还需要对输出模块进行更新
                if (moduleList.contains(arrow.getEndComponent()) &&
                        arrow.getEndComponent() instanceof OutputModuleComponent outputComponent) {
                    int deleteIndex = arrow.getEndIndex();
                    outputComponent.removeOutputByIndex(deleteIndex);
                    //需要检查其他指向输出端的箭头，将其位于删除索引之后的索引都减一，否则会出错
                    for (ArrowComponent updateArrow : arrowList) {
                        if (updateArrow.getEndComponent() instanceof OutputModuleComponent) {
                            if (updateArrow.getEndIndex() > deleteIndex) {
                                updateArrow.setEndIndex(updateArrow.getEndIndex() - 1);
                            }
                        }
                    }
                }
            }
        }

        //检查删除选中的箭头
        if (selectedArrow != null) {
            arrowList.remove(selectedArrow);
            //需要检查选中的箭头是否指向输出端，如果指向，则删除该箭头后要更新输出端数据和状态
            if (selectedArrow.getEndComponent() instanceof OutputModuleComponent outputComponent) {
                int deleteIndex = selectedArrow.getEndIndex();
                outputComponent.removeOutputByIndex(deleteIndex);
                //需要检查其他指向输出端的箭头，将其位于删除索引之后的索引都减一，否则会出错
                for (ArrowComponent arrow : arrowList) {
                    if (arrow.getEndComponent() instanceof OutputModuleComponent) {
                        if (arrow.getEndIndex() > deleteIndex) {
                            arrow.setEndIndex(arrow.getEndIndex() - 1);
                        }
                    }
                }
            }
            selectedArrow = null;
        }

        //更新箭头信息
        updateArrows();
    }

    //展示选中的模块参数，如果选中了多个，则不展示
    private void showModuleParameterDialog() {
        if (selectedModuleList.size() != 1) {
            JOptionPane.showMessageDialog(this,
                    Application.getString("workFlowPanel.showParaDialog.error1"));
            return;
        }
        WorkModuleComponent component = selectedModuleList.getFirst();

        if (component instanceof OutputModuleComponent) {
            JOptionPane.showMessageDialog(this, component.getTipMessage());
            return;
        }

        WorkModule module = component.getWorkModule();
        JDialog dialog;
        if (module instanceof InputHeaderModule) {
            if (module instanceof BatchInputHeaderModule) {
                dialog = new BatchInputModuleParameterDialog(SwingUtilities.getWindowAncestor(this),
                        module.getModuleInfo().getName() +
                                Application.getString("workFlowPanel.showParaDialog.title1"),
                        (BatchInputModuleComponent) component);
            } else {
                dialog = new InputModuleParameterDialog(SwingUtilities.getWindowAncestor(this),
                        module.getModuleInfo().getName() +
                                Application.getString("workFlowPanel.showParaDialog.title1"),
                        (InputModuleComponent) component);
            }
        } else {
            dialog = new ModuleParameterDialog(SwingUtilities.getWindowAncestor(this),
                    module.getModuleInfo().getName() +
                            Application.getString("workFlowPanel.showParaDialog.title2"),
                    module.getParameterList());
        }

        dialog.setVisible(true);
    }

    //更新所有的箭头信息
    private void updateArrows() {
        //更新箭头头尾位置
        for (ArrowComponent arrow : arrowList) {
            arrow.update();
        }
    }

    /**
     * 将所有模块的运行时状态进行重置
     */
    public void resetModulesRuntimeStatus() {
        for (ModuleComponent component : moduleList) {
            component.resetRunStatus();
        }
    }

    //=========关于拖放模块组件的事件监听器接口===========
    @Override
    public void dragEnter(DropTargetDragEvent dtde) {
    }

    @Override
    public void dragOver(DropTargetDragEvent dtde) {
    }

    @Override
    public void dropActionChanged(DropTargetDragEvent dtde) {
    }

    @Override
    public void dragExit(DropTargetEvent dte) {
    }

    @Override
    public void drop(DropTargetDropEvent dtde) {
        if (WorkflowManager.getInstance().isRunning()) {
            //如果正在运行，则当前工作台不能更改
            return;
        }
        //这里处理传递过来的数据
        Transferable transferable = dtde.getTransferable();
        if (dtde.isDataFlavorSupported(DataFlavor.stringFlavor)) {
            dtde.acceptDrop(dtde.getDropAction());
            try {
                String source = (String) transferable.getTransferData(DataFlavor.stringFlavor);
                Point point = dtde.getLocation();
                if (source.startsWith("T:")) {
                    String templateName = source.substring(2);
                    addWorkflowTemplate(templateName, point.x, point.y);
                } else if (source.startsWith("M:")) {
                    String moduleName = source.substring(2);
                    //拖放进来一个新的模块对像，将此对像加入到集合中
                    addWorkModule(moduleName, point.x, point.y);
                }
            } catch (UnsupportedFlavorException | IOException e) {
                System.err.println(
                        Application.getString("workFlowPanel.drag.exception") +
                                e.getLocalizedMessage());
                JOptionPane.showMessageDialog(this,
                        Application.getString("workFlowPanel.drag.exception") +
                                e.getLocalizedMessage());
            }
        }
    }

    /**
     * 更新界面的语言文本
     */
    public void updateUILanguage() {
        selectItem.setText(Application.getString("workFlowPanel.popupMenu.selectAll"));
        deleteItem.setText(Application.getString("workFlowPanel.popupMenu.delete"));
        moduleParameterItem.setText(Application.getString("workFlowPanel.popupMenu.parameter"));
    }

    /**
     * 弹出菜单的菜单项的事件监听器
     *
     * @author 赵远洋
     * @version 1.0
     * @date 2024/11/13
     */
    private class MenuActionListener implements ActionListener {

        @Override
        public void actionPerformed(ActionEvent e) {
            switch (e.getActionCommand()) {
                case "全选" -> {
                    selectedAll = true;
                    for (WorkModuleComponent component : moduleList) {
                        component.setSelected(true);
                    }
                }
                case "删除选中" -> deleteSelectedModule();
                case "模块参数" -> showModuleParameterDialog();
            }
        }
    }
}
