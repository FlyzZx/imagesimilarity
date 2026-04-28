import * as React from "react"
import { type VariantProps } from "class-variance-authority"
import { Button, buttonVariants } from "@/components/ui/button"
import { cn } from "@/lib/utils"
import {Spinner} from "@/components/ui/spinner";

export interface LoadingButtonProps
  extends React.ComponentProps<"button">,
    VariantProps<typeof buttonVariants> {
  isLoading?: boolean
  asChild?: boolean
}

const LoadingButton = React.forwardRef<HTMLButtonElement, LoadingButtonProps>(
  ({ className, variant, size, isLoading, children, disabled, asChild, ...props }, ref) => {
    return (
      <Button
        ref={ref}
        variant={variant}
        size={size}
        disabled={isLoading || disabled}
        asChild={asChild}
        className={cn("gap-2", className)}
        {...props}
      >
        {isLoading && !asChild && <Spinner className="size-4 animate-spin shrink-0" />}
        {children}
      </Button>
    )
  }
)
LoadingButton.displayName = "LoadingButton"

export { LoadingButton }