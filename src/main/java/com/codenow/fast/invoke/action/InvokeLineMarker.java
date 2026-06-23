package com.codenow.fast.invoke.action;

import com.intellij.codeInsight.daemon.GutterIconNavigationHandler;
import com.intellij.codeInsight.daemon.LineMarkerInfo;
import com.intellij.codeInsight.daemon.LineMarkerProvider;
import com.intellij.openapi.editor.markup.GutterIconRenderer;
import com.intellij.openapi.project.Project;
import com.intellij.psi.PsiElement;
import com.intellij.psi.PsiIdentifier;
import com.intellij.psi.PsiMethod;
import com.codenow.fast.invoke.core.InvokeToolService;
import com.codenow.fast.invoke.ui.common.Icons;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.List;

public class InvokeLineMarker implements LineMarkerProvider {

    /**
     * IntelliJ 把 Line Marker 的计算分成两个阶段：
     * - getLineMarkerInfo()：快速阶段，在 EDT（UI 线程）上逐个元素调用，必须快速返回，不能做耗时操作
     */
    @Override
    public @Nullable LineMarkerInfo<?> getLineMarkerInfo(@NotNull PsiElement element) {
        // 只处理标识符（即方法名、类名等）
        if (!(element instanceof PsiIdentifier)) {
            return null;
        }

        // 获取父元素：我们只关心方法
        PsiElement parent = element.getParent();
        if (!(parent instanceof PsiMethod method)) {
            return null;
        }

        // 自定义点击处理器
        GutterIconNavigationHandler<PsiElement> clickHandler = (e, elt) -> {
            Project project = elt.getProject();
            InvokeToolService toolService = project.getService(InvokeToolService.class);
            toolService.setBodyToPanel(method);
        };

        return new LineMarkerInfo<>(element, element.getTextRange(), Icons.INVOKE, this::getTooltip, clickHandler,
                GutterIconRenderer.Alignment.RIGHT, () -> "Invoke");
    }

    /**
     * collectSlowLineMarkers()：慢速阶段，在后台线程批量处理，适合做需要索引查找、跨文件分析等耗时操作
     */
    @Override
    public void collectSlowLineMarkers(@NotNull List<? extends PsiElement> elements,
                                       @NotNull Collection<? super LineMarkerInfo<?>> result) {
    }


    private String getTooltip(PsiElement elt) {
        // 可以在这里动态计算
        return "Invoke Method: " + ((PsiMethod) elt.getParent()).getName();
    }
}
